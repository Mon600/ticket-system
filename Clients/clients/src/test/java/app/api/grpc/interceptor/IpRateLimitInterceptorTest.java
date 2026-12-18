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

import java.time.Duration;
import java.util.Set;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("IpRateLimitInterceptor: проверка default, heavy и excluded лимитов")
class IpRateLimitInterceptorTest {

    private static final String HEAVY_METHOD = "ClientAuthService/Login";
    private static final String HEAVY_FULL_METHOD = "app.auth.v1.ClientAuthService/Login";
    private static final String DEFAULT_METHOD = "ClientService/GetMe";
    private static final String EXCLUDED_METHOD = "grpc.health.v1.Health/Check";

    private static final String TRUSTED_PROXY_1 = "10.0.0.1";
    private static final String TRUSTED_PROXY_2 = "10.0.0.2";

    private static final Metadata.Key<String> X_FORWARDED_FOR =
            Metadata.Key.of("x-forwarded-for", Metadata.ASCII_STRING_MARSHALLER);
    private static final Metadata.Key<String> RETRY_AFTER =
            Metadata.Key.of("retry-after", Metadata.ASCII_STRING_MARSHALLER);

    @Mock
    private ServerCallHandler<Object, Object> next;

    private RateLimitProperties properties;
    private IpRateLimitInterceptor interceptor;
    private ServerCall.Listener<Object> delegate;
    private Metadata headers;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);

        properties = new RateLimitProperties();
        properties.setTrustProxy(true);
        properties.setTrustedProxies(Set.of(TRUSTED_PROXY_1, TRUSTED_PROXY_2));
        properties.setDefaultLimit(new RateLimitProperties.LimitConfig(10, 10, Duration.ofMinutes(1)));
        properties.setHeavyLimit(new RateLimitProperties.LimitConfig(5, 5, Duration.ofMinutes(1)));
        properties.getHeavyMethods().setMethods(Set.of(HEAVY_METHOD));
        properties.setExcludedMethods(Set.of(EXCLUDED_METHOD));

        interceptor = new IpRateLimitInterceptor(properties);
        delegate = new ServerCall.Listener<>() {};
        headers = new Metadata();
        when(next.startCall(any(), any())).thenReturn(delegate);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    private ServerCall<Object, Object> callFrom(String method, String ip) {
        return GrpcTestCalls.unaryCall(method, GrpcTestCalls.remoteAddress(ip));
    }

    @Test
    @DisplayName("исключённый метод (excludedMethods) проходит без ограничений")
    void excludedMethodAlwaysPasses() {
        for (int i = 0; i < 25; i++) {
            ServerCall<Object, Object> call = callFrom(EXCLUDED_METHOD, "192.0.2.1");
            ServerCall.Listener<Object> listener = interceptor.interceptCall(call, headers, next);
            assertThat(listener).isSameInstanceAs(delegate);
            verify(call, never()).close(any(), any());
        }
        verify(next, times(25)).startCall(any(), any());
    }

    @Test
    @DisplayName("обычный метод (defaultLimit): 10 запросов проходят, 11-й блокируется")
    void defaultMethodLimitIsTen() {
        for (int i = 0; i < 10; i++) {
            ServerCall<Object, Object> call = callFrom(DEFAULT_METHOD, "192.0.2.5");
            assertThat(interceptor.interceptCall(call, headers, next)).isSameInstanceAs(delegate);
            verify(call, never()).close(any(), any());
        }

        ServerCall<Object, Object> eleventh = callFrom(DEFAULT_METHOD, "192.0.2.5");
        interceptor.interceptCall(eleventh, headers, next);

        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(eleventh).close(statusCaptor.capture(), any(Metadata.class));
        assertThat(statusCaptor.getValue().getCode()).isEqualTo(Status.Code.RESOURCE_EXHAUSTED);
    }

    @Test
    @DisplayName("heavy-метод: 5 запросов проходят, 6-й -> RESOURCE_EXHAUSTED и retry-after")
    void sixthRequestOnHeavyMethodIsRejected() {
        for (int i = 0; i < 5; i++) {
            ServerCall<Object, Object> call = callFrom(HEAVY_METHOD, "192.0.2.10");
            assertThat(interceptor.interceptCall(call, headers, next)).isSameInstanceAs(delegate);
            verify(call, never()).close(any(), any());
        }

        ServerCall<Object, Object> sixth = callFrom(HEAVY_METHOD, "192.0.2.10");
        ServerCall.Listener<Object> listener = interceptor.interceptCall(sixth, headers, next);

        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        ArgumentCaptor<Metadata> trailersCaptor = ArgumentCaptor.forClass(Metadata.class);
        verify(sixth).close(statusCaptor.capture(), trailersCaptor.capture());

        assertThat(statusCaptor.getValue().getCode()).isEqualTo(Status.Code.RESOURCE_EXHAUSTED);
        assertThat(statusCaptor.getValue().getDescription()).startsWith("Too many requests. Retry after ");
        assertThat(trailersCaptor.getValue().get(RETRY_AFTER)).isNotNull();
        assertThat(listener).isNotSameInstanceAs(delegate);
        verify(next, times(5)).startCall(any(), any());
    }

    @Test
    @DisplayName("разные методы имеют независимые бакеты для одного IP")
    void differentMethodsHaveIndependentBuckets() {
        for (int i = 0; i < 6; i++) {
            interceptor.interceptCall(callFrom(HEAVY_METHOD, "192.0.2.15"), headers, next);
        }

        ServerCall<Object, Object> otherMethod = callFrom(DEFAULT_METHOD, "192.0.2.15");
        assertThat(interceptor.interceptCall(otherMethod, headers, next)).isSameInstanceAs(delegate);
        verify(otherMethod, never()).close(any(), any());
    }

    @Test
    @DisplayName("у разных IP независимые бакеты")
    void differentIpsHaveIndependentBuckets() {
        for (int i = 0; i < 6; i++) {
            interceptor.interceptCall(callFrom(HEAVY_METHOD, "192.0.2.20"), headers, next);
        }
        ServerCall<Object, Object> otherIp = callFrom(HEAVY_METHOD, "192.0.2.21");
        assertThat(interceptor.interceptCall(otherIp, headers, next)).isSameInstanceAs(delegate);
        verify(otherIp, never()).close(any(), any());
    }

    @Test
    @DisplayName("x-forwarded-for от доверенного прокси: берётся первый IP, он и лимитируется")
    void usesFirstIpFromXForwardedForWhenFromTrustedProxy() {
        headers.put(X_FORWARDED_FOR, "203.0.113.7, 10.0.0.1");

        for (int i = 0; i < 5; i++) {
            String proxyIp = (i % 2 == 0) ? TRUSTED_PROXY_1 : TRUSTED_PROXY_2;
            ServerCall<Object, Object> call = callFrom(HEAVY_METHOD, proxyIp);
            assertThat(interceptor.interceptCall(call, headers, next)).isSameInstanceAs(delegate);
        }

        ServerCall<Object, Object> sixth = callFrom(HEAVY_METHOD, TRUSTED_PROXY_1);
        interceptor.interceptCall(sixth, headers, next);

        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(sixth).close(captor.capture(), any(Metadata.class));
        assertThat(captor.getValue().getCode()).isEqualTo(Status.Code.RESOURCE_EXHAUSTED);
    }

    @Test
    @DisplayName("x-forwarded-for от недоверенного IP игнорируется (защита от IP spoofing)")
    void ignoresXForwardedForFromUntrustedSource() {
        String attackerIp = "198.51.100.50";

        for (int i = 0; i < 5; i++) {
            Metadata spoofed = new Metadata();
            spoofed.put(X_FORWARDED_FOR, "203.0.113." + i);
            ServerCall<Object, Object> call = callFrom(HEAVY_METHOD, attackerIp);
            assertThat(interceptor.interceptCall(call, spoofed, next)).isSameInstanceAs(delegate);
        }

        Metadata spoofedSixth = new Metadata();
        spoofedSixth.put(X_FORWARDED_FOR, "203.0.113.99");
        ServerCall<Object, Object> sixth = callFrom(HEAVY_METHOD, attackerIp);
        interceptor.interceptCall(sixth, spoofedSixth, next);

        verify(sixth).close(any(Status.class), any(Metadata.class));
    }

    @Test
    @DisplayName("пробелы вокруг forwarded IP обрезаются")
    void trimsForwardedIp() {
        Metadata withSpaces = new Metadata();
        withSpaces.put(X_FORWARDED_FOR, "  203.0.113.8 , 10.0.0.2");
        for (int i = 0; i < 5; i++) {
            interceptor.interceptCall(callFrom(HEAVY_METHOD, TRUSTED_PROXY_1), withSpaces, next);
        }

        Metadata trimmed = new Metadata();
        trimmed.put(X_FORWARDED_FOR, "203.0.113.8");
        ServerCall<Object, Object> sixth = callFrom(HEAVY_METHOD, TRUSTED_PROXY_2);
        interceptor.interceptCall(sixth, trimmed, next);

        verify(sixth).close(any(Status.class), any(Metadata.class));
    }

    @Test
    @DisplayName("пустой x-forwarded-for игнорируется, используется remote-адрес")
    void blankForwardedHeaderFallsBackToRemoteAddress() {
        headers.put(X_FORWARDED_FOR, "   ");
        for (int i = 0; i < 5; i++) {
            interceptor.interceptCall(callFrom(HEAVY_METHOD, "192.0.2.30"), headers, next);
        }
        ServerCall<Object, Object> sixth = callFrom(HEAVY_METHOD, "192.0.2.30");
        interceptor.interceptCall(sixth, headers, next);

        verify(sixth).close(any(Status.class), any(Metadata.class));
    }

    @Test
    @DisplayName("без remote-адреса запрос пропускается без блокировки")
    void missingRemoteAddressPassesThrough() {
        for (int i = 0; i < 10; i++) {
            ServerCall<Object, Object> call = GrpcTestCalls.unaryCall(HEAVY_METHOD, Attributes.EMPTY);
            assertThat(interceptor.interceptCall(call, headers, next)).isSameInstanceAs(delegate);
            verify(call, never()).close(any(), any());
        }
    }
}