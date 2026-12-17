package app.api.grpc.interceptor;

import app.api.grpc.interceptor.exception.InvalidTokenException;
import app.api.grpc.interceptor.exception.NoAccessException;
import app.api.grpc.interceptor.exception.NoHeaderException;
import app.api.grpc.interceptor.utils.AccessPolicy;
import app.api.grpc.interceptor.utils.BearerExtractor;
import app.api.grpc.testutil.GrpcTestCalls;
import io.grpc.Context;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.Status;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("AuthInterceptor: аутентификация и маппинг ошибок на gRPC-статусы")
class AuthInterceptorTest {

    private static final String METHOD = "ClientService/GetMe";
    private static final UUID USER_ID = UUID.fromString("33333333-3333-3333-3333-333333333333");

    @Mock
    private BearerExtractor bearerExtractor;
    @Mock
    private AccessPolicy accessPolicy;
    @Mock
    private ServerCallHandler<Object, Object> next;

    private AuthInterceptor interceptor;
    private ServerCall<Object, Object> call;
    private Metadata headers;
    private ServerCall.Listener<Object> delegate;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        interceptor = new AuthInterceptor(bearerExtractor, accessPolicy);
        call = GrpcTestCalls.unaryCall(METHOD);
        headers = new Metadata();
        delegate = new ServerCall.Listener<>() {
        };
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    private Status capturedCloseStatus() {
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(call).close(captor.capture(), any(Metadata.class));
        return captor.getValue();
    }

    @Test
    @DisplayName("публичный метод проходит без токена")
    void publicMethodBypassesAuth() {
        when(accessPolicy.isPublicMethod(call)).thenReturn(true);
        when(next.startCall(call, headers)).thenReturn(delegate);

        ServerCall.Listener<Object> listener = interceptor.interceptCall(call, headers, next);

        assertThat(listener).isSameInstanceAs(delegate);
        verifyNoInteractions(bearerExtractor);
        verify(call, never()).close(any(), any());
    }

    @Test
    @DisplayName("валидный токен: проверка доступа + вызов внутри контекста с userId")
    void validTokenPropagatesContext() {
        Context ctx = Context.current()
                .withValue(BearerExtractor.USER_ID_CONTEXT_KEY, USER_ID.toString());
        when(accessPolicy.isPublicMethod(call)).thenReturn(false);
        when(bearerExtractor.extractToken(headers)).thenReturn(ctx);

        AtomicReference<String> userIdInsideCall = new AtomicReference<>();
        when(next.startCall(call, headers)).thenAnswer(invocation -> {
            userIdInsideCall.set(BearerExtractor.USER_ID_CONTEXT_KEY.get());
            return delegate;
        });

        ServerCall.Listener<Object> listener = interceptor.interceptCall(call, headers, next);

        assertThat(listener).isNotNull();
        assertThat(userIdInsideCall.get()).isEqualTo(USER_ID.toString());
        verify(accessPolicy).CheckAccess(call, ctx);
        verify(call, never()).close(any(), any());
    }

    @Test
    @DisplayName("нет заголовка -> UNAUTHENTICATED 'No bearer headers'")
    void noHeaderMapsToUnauthenticated() {
        when(accessPolicy.isPublicMethod(call)).thenReturn(false);
        when(bearerExtractor.extractToken(headers)).thenThrow(new NoHeaderException("no header"));

        interceptor.interceptCall(call, headers, next);

        Status status = capturedCloseStatus();
        assertThat(status.getCode()).isEqualTo(Status.Code.UNAUTHENTICATED);
        assertThat(status.getDescription()).isEqualTo("No bearer headers");
        verify(next, never()).startCall(any(), any());
    }

    @Test
    @DisplayName("невалидный токен -> UNAUTHENTICATED 'Invalid token'")
    void invalidTokenMapsToUnauthenticated() {
        when(accessPolicy.isPublicMethod(call)).thenReturn(false);
        when(bearerExtractor.extractToken(headers)).thenThrow(new InvalidTokenException("bad"));

        interceptor.interceptCall(call, headers, next);

        Status status = capturedCloseStatus();
        assertThat(status.getCode()).isEqualTo(Status.Code.UNAUTHENTICATED);
        assertThat(status.getDescription()).isEqualTo("Invalid token");
    }

    @Test
    @DisplayName("JwtException -> UNAUTHENTICATED 'Invalid token'")
    void jwtExceptionMapsToUnauthenticated() {
        when(accessPolicy.isPublicMethod(call)).thenReturn(false);
        when(bearerExtractor.extractToken(headers)).thenThrow(new JwtException("expired"));

        interceptor.interceptCall(call, headers, next);

        Status status = capturedCloseStatus();
        assertThat(status.getCode()).isEqualTo(Status.Code.UNAUTHENTICATED);
        assertThat(status.getDescription()).isEqualTo("Invalid token");
    }

    @Test
    @DisplayName("нет прав -> PERMISSION_DENIED 'Forbidden'")
    void noAccessMapsToPermissionDenied() {
        Context ctx = Context.current();
        when(accessPolicy.isPublicMethod(call)).thenReturn(false);
        when(bearerExtractor.extractToken(headers)).thenReturn(ctx);
        doThrow(new NoAccessException("Forbidden")).when(accessPolicy).CheckAccess(call, ctx);

        interceptor.interceptCall(call, headers, next);

        Status status = capturedCloseStatus();
        assertThat(status.getCode()).isEqualTo(Status.Code.PERMISSION_DENIED);
        assertThat(status.getDescription()).isEqualTo("Forbidden");
        verify(next, never()).startCall(any(), any());
    }

    @Test
    @DisplayName("неожиданная ошибка -> INTERNAL 'Internal server error'")
    void unexpectedErrorMapsToInternal() {
        when(accessPolicy.isPublicMethod(call)).thenReturn(false);
        when(bearerExtractor.extractToken(headers)).thenThrow(new IllegalStateException("boom"));

        interceptor.interceptCall(call, headers, next);

        Status status = capturedCloseStatus();
        assertThat(status.getCode()).isEqualTo(Status.Code.INTERNAL);
        assertThat(status.getDescription()).isEqualTo("Internal server error");
    }

    @Test
    @DisplayName("после отказа возвращается пустой listener, а не делегат")
    void abortedCallReturnsNoopListener() {
        when(accessPolicy.isPublicMethod(call)).thenReturn(false);
        when(bearerExtractor.extractToken(headers)).thenThrow(new NoHeaderException("no header"));

        ServerCall.Listener<Object> listener = interceptor.interceptCall(call, headers, next);

        assertThat(listener).isNotNull();
        assertThat(listener).isNotSameInstanceAs(delegate);
        // вызовы жизненного цикла на пустом listener не падают
        listener.onHalfClose();
        listener.onCancel();
    }
}