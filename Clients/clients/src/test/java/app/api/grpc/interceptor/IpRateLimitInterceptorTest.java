package app.api.grpc.interceptor;

import app.api.grpc.interceptor.properties.RateLimitProperties;
import app.api.grpc.testutil.GrpcTestCalls;
import io.grpc.Attributes;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.Status;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Set;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("IpRateLimitInterceptor: лимит 5 запросов/мин на IP для ограничиваемых методов")
class IpRateLimitInterceptorTest {

    private static final String LIMITED_METHOD = "ClientAuthService/Login";
    private static final String FREE_METHOD = "ClientService/GetMe";
    private static final Metadata.Key<String> X_FORWARDED_FOR =
            Metadata.Key.of("x-forwarded-for", Metadata.ASCII_STRING_MARSHALLER);

    @Mock
    private ServerCallHandler<Object, Object> next;

    private IpRateLimitInterceptor interceptor;
    private ServerCall.Listener<Object> delegate;
    private Metadata headers;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        RateLimitProperties properties = new RateLimitProperties();
        properties.setLimitedMethods(Set.of(LIMITED_METHOD));
        interceptor = new IpRateLimitInterceptor(properties);
        delegate = new ServerCall.Listener<>() {
        };
        headers = new Metadata();
        when(next.startCall(any(), any())).thenReturn(delegate);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    private ServerCall<Object, Object> callFrom(String ip) {
        return GrpcTestCalls.unaryCall(LIMITED_METHOD, GrpcTestCalls.remoteAddress(ip));
    }

    @Test
    @DisplayName("метод вне списка лимитов проходит без ограничений")
    void unlimitedMethodAlwaysPasses() {
        for (int i = 0; i < 20; i++) {
            ServerCall<Object, Object> call = GrpcTestCalls.unaryCall(FREE_METHOD);
            ServerCall.Listener<Object> listener = interceptor.interceptCall(call, headers, next);
            assertThat(listener).isSameInstanceAs(delegate);
            verify(call, never()).close(any(), any());
        }
        verify(next, times(20)).startCall(any(), any());
    }

    @Test
    @DisplayName("первые 5 запросов проходят, 6-й -> RESOURCE_EXHAUSTED 'Too many requests'")
    void sixthRequestFromSameIpIsRejected() {
        for (int i = 0; i < 5; i++) {
            ServerCall<Object, Object> call = callFrom("192.0.2.10");
            assertThat(interceptor.interceptCall(call, headers, next)).isSameInstanceAs(delegate);
            verify(call, never()).close(any(), any());
        }

        ServerCall<Object, Object> sixth = callFrom("192.0.2.10");
        ServerCall.Listener<Object> listener = interceptor.interceptCall(sixth, headers, next);

        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(sixth).close(captor.capture(), any(Metadata.class));
        assertThat(captor.getValue().getCode()).isEqualTo(Status.Code.RESOURCE_EXHAUSTED);
        assertThat(captor.getValue().getDescription()).isEqualTo("Too many requests");
        assertThat(listener).isNotSameInstanceAs(delegate);
        verify(next, times(5)).startCall(any(), any());
    }

    @Test
    @DisplayName("у разных IP независимые бакеты")
    void differentIpsHaveIndependentBuckets() {
        for (int i = 0; i < 6; i++) {
            interceptor.interceptCall(callFrom("192.0.2.20"), headers, next);
        }
        // IP .20 исчерпан, а .21 ещё нет
        ServerCall<Object, Object> otherIp = callFrom("192.0.2.21");
        assertThat(interceptor.interceptCall(otherIp, headers, next)).isSameInstanceAs(delegate);
        verify(otherIp, never()).close(any(), any());
    }

    @Test
    @DisplayName("x-forwarded-for: берётся первый IP из списка, он и лимитируется")
    void usesFirstIpFromXForwardedFor() {
        headers.put(X_FORWARDED_FOR, "203.0.113.7, 10.0.0.1");

        // разные remote-адреса, но один и тот же forwarded IP -> один бакет
        for (int i = 0; i < 5; i++) {
            ServerCall<Object, Object> call = callFrom("10.10.0." + i);
            assertThat(interceptor.interceptCall(call, headers, next)).isSameInstanceAs(delegate);
        }
        ServerCall<Object, Object> sixth = callFrom("10.10.0.99");
        interceptor.interceptCall(sixth, headers, next);

        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(sixth).close(captor.capture(), any(Metadata.class));
        assertThat(captor.getValue().getCode()).isEqualTo(Status.Code.RESOURCE_EXHAUSTED);
    }

    @Test
    @DisplayName("пробелы вокруг forwarded IP обрезаются")
    void trimsForwardedIp() {
        Metadata withSpaces = new Metadata();
        withSpaces.put(X_FORWARDED_FOR, "  203.0.113.8 , 10.0.0.2");
        for (int i = 0; i < 5; i++) {
            interceptor.interceptCall(callFrom("10.11.0.1"), withSpaces, next);
        }

        Metadata trimmed = new Metadata();
        trimmed.put(X_FORWARDED_FOR, "203.0.113.8");
        ServerCall<Object, Object> sixth = callFrom("10.11.0.2");
        interceptor.interceptCall(sixth, trimmed, next);

        verify(sixth).close(any(Status.class), any(Metadata.class));
    }

    @Test
    @DisplayName("пустой x-forwarded-for игнорируется, используется remote-адрес")
    void blankForwardedHeaderFallsBackToRemoteAddress() {
        headers.put(X_FORWARDED_FOR, "   ");
        for (int i = 0; i < 5; i++) {
            interceptor.interceptCall(callFrom("192.0.2.30"), headers, next);
        }
        ServerCall<Object, Object> sixth = callFrom("192.0.2.30");
        interceptor.interceptCall(sixth, headers, next);

        verify(sixth).close(any(Status.class), any(Metadata.class));
    }

    @Test
    @DisplayName("без remote-адреса все запросы попадают в общий бакет 'unknown'")
    void unknownAddressSharesBucket() {
        for (int i = 0; i < 5; i++) {
            ServerCall<Object, Object> call = GrpcTestCalls.unaryCall(LIMITED_METHOD, Attributes.EMPTY);
            assertThat(interceptor.interceptCall(call, headers, next)).isSameInstanceAs(delegate);
        }
        ServerCall<Object, Object> sixth = GrpcTestCalls.unaryCall(LIMITED_METHOD, Attributes.EMPTY);
        interceptor.interceptCall(sixth, headers, next);

        verify(sixth).close(any(Status.class), any(Metadata.class));
    }
}