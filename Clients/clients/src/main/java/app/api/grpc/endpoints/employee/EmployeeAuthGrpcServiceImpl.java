package app.api.grpc.endpoints.employee;


import app.api.grpc.endpoints.base.AuthGrpcService;
import app.api.grpc.mapper.base.BaseAuthMapper;
import app.application.cases.admin.commands.EmployeeRegisterCommand;
import app.application.cases.auth.base.UserAuthCases;
import app.domain.model.Employee;
import app.generated.*;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;


@GrpcService
public class EmployeeAuthGrpcServiceImpl extends EmployeeAuthServiceGrpc.EmployeeAuthServiceImplBase {
    private final AuthGrpcService<Employee, EmployeeRegisterCommand, RegisterRequest> authGrpcService;

    public EmployeeAuthGrpcServiceImpl(UserAuthCases<Employee, EmployeeRegisterCommand> userAuthCases, BaseAuthMapper<RegisterRequest, EmployeeRegisterCommand> mapper) {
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