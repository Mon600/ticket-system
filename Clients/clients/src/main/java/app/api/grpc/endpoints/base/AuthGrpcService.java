package app.api.grpc.endpoints.base;

import app.api.grpc.mapper.base.BaseAuthMapper;
import app.api.grpc.support.ContextHelper;
import app.application.cases.auth.base.BaseRegisterCommand;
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
public class AuthGrpcService<D extends BaseUserModel, R extends BaseRegisterCommand, REQ extends GeneratedMessage> {
    private final UserAuthCases<D, R> authCases;
    private final BaseAuthMapper<REQ, R> mapper;

    public void register(REQ request, StreamObserver<TokenPairResponse> responseObserver) {
        TokenPair tokens = authCases.register(mapper.fromRegisterDto(request));
        responseObserver.onNext(mapper.fromTokenDto(tokens));
        responseObserver.onCompleted();
    }

    public void login(LoginRequest request, StreamObserver<TokenPairResponse> responseObserver) {
        TokenPair tokens = authCases.login(mapper.fromLoginDto(request));
        responseObserver.onNext(mapper.fromTokenDto(tokens));
        responseObserver.onCompleted();
    }

    public void changePassword(ChangePasswordRequest request, StreamObserver<TokenPairResponse> responseObserver) {
        String accessToken = ContextHelper.getAccessTokenFromContext();
        TokenPair tokens = authCases.changePassword(accessToken, mapper.fromChangePasswordDto(request));
        responseObserver.onNext(
                mapper.fromTokenDto(tokens)
        );
        responseObserver.onCompleted();
    }

    public void getResetPasswordToken(ResetTokenRequest request, StreamObserver<ResetTokenResponse> responseObserver) {
        authCases.getResetToken(mapper.fromResetTokenDto(request));
        responseObserver.onNext(
                ResetTokenResponse.newBuilder()
                        .setMessage("Letter was sent to your email").build()
        );
        responseObserver.onCompleted();
    }

    public void resetPassword(ResetPasswordRequest message, StreamObserver<ResetPasswordResponse> responseObserver) {
        authCases.resetPassword(mapper.fromResetPasswordDto(message));
        responseObserver.onNext(
                ResetPasswordResponse.newBuilder()
                        .setMessage("Password was changed.").build()
        );
        responseObserver.onCompleted();
    }
}