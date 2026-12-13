package app.api.grpc.endpoints.client;

import app.api.grpc.endpoints.base.AuthGrpcService;
import app.api.grpc.mapper.base.BaseAuthMapper;
import app.application.cases.auth.base.UserAuthCases;
import app.application.cases.auth.commands.RegisterCommand;
import app.domain.model.Client;
import app.generated.*;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;


@GrpcService
public class ClientAuthGrpcServiceImpl extends ClientAuthServiceGrpc.ClientAuthServiceImplBase {
    private final AuthGrpcService<Client, RegisterCommand, RegisterRequest> authGrpcService;

    public ClientAuthGrpcServiceImpl(UserAuthCases<Client, RegisterCommand> userAuthCases, BaseAuthMapper<RegisterRequest, RegisterCommand> mapper) {
        this.authGrpcService = new AuthGrpcService<>(userAuthCases, mapper);
    }

    @Override
    public void login(LoginRequest request, StreamObserver<TokenPairResponse> responseObserver) {
        authGrpcService.login(request, responseObserver);
    }

    @Override
    public void changePassword(ChangePasswordRequest request, StreamObserver<TokenPairResponse> responseObserver) {
        authGrpcService.changePassword(request, responseObserver);
    }

    @Override
    public void getResetPasswordToken(ResetTokenRequest request, StreamObserver<ResetTokenResponse> responseObserver) {
        authGrpcService.getResetPasswordToken(request, responseObserver);
    }

    @Override
    public void resetPassword(ResetPasswordRequest request, StreamObserver<ResetPasswordResponse> responseObserver) {
        authGrpcService.resetPassword(request, responseObserver);
    }
}