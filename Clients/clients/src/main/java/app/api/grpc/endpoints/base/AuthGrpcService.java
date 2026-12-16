package app.api.grpc.endpoints.base;

import app.api.grpc.mapper.base.BaseAuthMapper;
import app.api.grpc.support.ContextHelper;
import app.application.cases.auth.base.UserAuthCases;
import app.application.cases.token.results.TokenPair;
import app.domain.model.base.BaseUserModel;
import app.generated.*;
import com.google.protobuf.GeneratedMessage;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;


/**
 * Common logic for Users auth grpc services
 * @param <D> - Domain model type
 */
@RequiredArgsConstructor
public class AuthGrpcService<D extends BaseUserModel> {
    private final UserAuthCases<D> authCases;
    private final BaseAuthMapper mapper;

    public void login(LoginRequest request, StreamObserver<TokenPairResponse> responseObserver) {
        TokenPair tokens = authCases.login(mapper.fromLoginDto(request));
        response(mapper.fromTokenDto(tokens), responseObserver);
    }

    public void changePassword(ChangePasswordRequest request, StreamObserver<TokenPairResponse> responseObserver) {
        String accessToken = ContextHelper.getAccessTokenFromContext();
        TokenPair tokens = authCases.changePassword(accessToken, mapper.fromChangePasswordDto(request));
        response(mapper.fromTokenDto(tokens),
                responseObserver);
    }

    public void getResetPasswordToken(ResetTokenRequest request, StreamObserver<ResetTokenResponse> responseObserver) {
        authCases.getResetToken(mapper.fromResetTokenDto(request));
        response(ResetTokenResponse.newBuilder()
                        .setMessage("Letter was sent to your email")
                .build(),
                responseObserver);
    }

    public void resetPassword(ResetPasswordRequest message, StreamObserver<ResetPasswordResponse> responseObserver) {
        authCases.resetPassword(mapper.fromResetPasswordDto(message));
        response(
                ResetPasswordResponse.newBuilder()
                        .setMessage("Password reset successfully!")
                        .build(),
                responseObserver);

    }

    private <T extends GeneratedMessage> void response(T message,  StreamObserver<T> responseObserver) {
        responseObserver.onNext(message);
        responseObserver.onCompleted();
    }
}