package app.api.grpc.endpoints.employee;


import app.api.grpc.endpoints.base.UserGrpcService;
import app.api.grpc.mapper.base.BaseUserGrpcMapper;
import app.application.cases.user.base.UserCases;
import app.application.cases.user.results.BaseUserResult;
import app.domain.model.Employee;
import app.generated.*;
import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
public class EmployeeGrpcServiceImpl extends EmployeeServiceGrpc.EmployeeServiceImplBase {
    private final UserGrpcService<Employee, BaseUserResult, DataResponse> userGrpcService;

    public EmployeeGrpcServiceImpl(
            UserCases<Employee, BaseUserResult> userCases,
            BaseUserGrpcMapper<BaseUserResult, DataResponse> mapper) {
        this.userGrpcService = new UserGrpcService<>(userCases, mapper);
    }

    @Override
    public void getMe(Empty request, StreamObserver<DataResponse> responseObserver) {
        userGrpcService.getMe(request, responseObserver);
    }

    @Override
    public void getById(IdRequest request, StreamObserver<DataResponse> responseObserver) {
        userGrpcService.getById(request, responseObserver);
    }

    @Override
    public void getByEmail(EmailRequest request, StreamObserver<DataResponse> responseObserver) {
        userGrpcService.getByEmail(request, responseObserver);
    }

    @Override
    public void edit(DataRequest request, StreamObserver<DataResponse> responseObserver) {
        userGrpcService.edit(request, responseObserver);
    }
}