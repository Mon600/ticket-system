package app.api.grpc.interceptor;

import app.api.grpc.testutil.GrpcTestCalls;
import app.generated.ChangePasswordRequest;
import app.generated.LoginRequest;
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

import static com.google.common.truth.Truth.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("ValidateInterceptor: protovalidate-валидация входящих сообщений")
class ValidateInterceptorTest {

    @Mock
    private ServerCallHandler<Object, Object> next;
    @Mock
    private ServerCall.Listener<Object> delegate;

    private ValidateInterceptor interceptor;
    private ServerCall<Object, Object> call;
    private Metadata headers;
    private ServerCall.Listener<Object> listener;
    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        interceptor = new ValidateInterceptor();
        call = GrpcTestCalls.unaryCall("ClientAuthService/Login");
        headers = new Metadata();
        when(next.startCall(call, headers)).thenReturn(delegate);
        listener = interceptor.interceptCall(call, headers, next);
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
    @DisplayName("валидный LoginRequest доходит до обработчика")
    void validMessageIsDelivered() {
        LoginRequest request = LoginRequest.newBuilder()
                .setEmail("user@example.com")
                .setPassword("password123")
                .build();

        listener.onMessage(request);

        verify(delegate).onMessage(request);
        verify(call, never()).close(any(), any());
    }

    @Test
    @DisplayName("невалидный email -> INVALID_ARGUMENT, сообщение не доставляется")
    void invalidEmailAbortsCall() {
        LoginRequest request = LoginRequest.newBuilder()
                .setEmail("not-an-email")
                .setPassword("password123")
                .build();

        listener.onMessage(request);

        Status status = capturedCloseStatus();
        assertThat(status.getCode()).isEqualTo(Status.Code.INVALID_ARGUMENT);
        assertThat(status.getDescription()).isEqualTo("Incorrect data. Check data and try again");
        verify(delegate, never()).onMessage(any());
    }

    @Test
    @DisplayName("слишком короткий новый пароль -> INVALID_ARGUMENT")
    void shortPasswordAbortsCall() {
        ChangePasswordRequest request = ChangePasswordRequest.newBuilder()
                .setOldPassword("oldpassword1")
                .setNewPassword("ab1") // min_len = 8
                .build();

        listener.onMessage(request);

        assertThat(capturedCloseStatus().getCode()).isEqualTo(Status.Code.INVALID_ARGUMENT);
        verify(delegate, never()).onMessage(any());
    }

    @Test
    @DisplayName("пароль без цифры -> INVALID_ARGUMENT (CEL-правило)")
    void passwordWithoutDigitAbortsCall() {
        ChangePasswordRequest request = ChangePasswordRequest.newBuilder()
                .setOldPassword("oldpassword1")
                .setNewPassword("onlyletters")
                .build();

        listener.onMessage(request);

        assertThat(capturedCloseStatus().getCode()).isEqualTo(Status.Code.INVALID_ARGUMENT);
        verify(delegate, never()).onMessage(any());
    }

    @Test
    @DisplayName("валидный ChangePasswordRequest доходит до обработчика")
    void validChangePasswordIsDelivered() {
        ChangePasswordRequest request = ChangePasswordRequest.newBuilder()
                .setOldPassword("oldpassword1")
                .setNewPassword("newpassword2")
                .build();

        listener.onMessage(request);

        verify(delegate).onMessage(request);
        verify(call, never()).close(any(), any());
    }

    @Test
    @DisplayName("не-proto сообщение проходит без валидации")
    void nonProtoMessagePassesThrough() {
        Object plainMessage = "not a protobuf message";

        listener.onMessage(plainMessage);

        verify(delegate).onMessage(plainMessage);
        verify(call, never()).close(any(), any());
    }

    @Test
    @DisplayName("onHalfClose без ошибок пробрасывается делегату")
    void halfCloseIsForwarded() {
        listener.onHalfClose();

        verify(delegate).onHalfClose();
    }

    @Test
    @DisplayName("после abort onHalfClose не должен доходить до обработчика")
    void halfCloseAfterAbortShouldBeSuppressed() {
        listener.onMessage(LoginRequest.newBuilder().setEmail("bad").build());
        listener.onHalfClose();

        verify(delegate, never()).onHalfClose();
    }
}