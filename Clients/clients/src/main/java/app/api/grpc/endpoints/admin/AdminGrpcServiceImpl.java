package app.api.grpc.endpoints.admin;

import app.api.grpc.mapper.AdminGrpcMapper;
import app.api.grpc.mapper.base.BaseCollectionGrpcMapper;
import app.api.grpc.mapper.base.BaseUserGrpcMapper;
import app.application.cases.admin.AdminCases;
import app.application.cases.user.results.BaseUserResult;
import app.application.cases.user.results.ClientResult;
import app.generated.*;
import com.google.protobuf.Empty;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import org.springframework.grpc.server.service.GrpcService;

import java.util.UUID;

@GrpcService
@RequiredArgsConstructor
public class AdminGrpcServiceImpl extends AdminServiceGrpc.AdminServiceImplBase {
    private final AdminCases adminCases;
    private final AdminGrpcMapper authGrpcMapper;
    private final BaseUserGrpcMapper<BaseUserResult, DataResponse> employeeGrpcMapper;
    private final BaseCollectionGrpcMapper<BaseUserResult, AllEmployeesResponse, DataResponse> employeesCollectionGrpcMapper;
    private final BaseCollectionGrpcMapper<ClientResult, AllClientsResponse, ClientDataResponse> clientsCollectionGrpcMapper;

    @Override
    public void registerEmployee(EmployeeRegisterRequest request, StreamObserver<DataResponse> streamObserver) {
        streamObserver.onNext(
                employeeGrpcMapper.toProto(
                        adminCases.register(
                                authGrpcMapper.fromRegisterDto(request)
                        )
                )
        );
        streamObserver.onCompleted();
    }

    @Override
    public void deleteEmployee(DeleteEmployeeRequest request, StreamObserver<DataResponse> streamObserver) {
        streamObserver.onNext(
                employeeGrpcMapper.toProto(
                        adminCases.delete(
                        UUID.fromString(
                                request.getEmployeeUuid()
                        )
                    )
                )
        );
        streamObserver.onCompleted();
    }

    @Override
    public void getAllEmployees(Empty request, StreamObserver<AllEmployeesResponse> streamObserver) {
        streamObserver.onNext(
                employeesCollectionGrpcMapper.toProto(
                        adminCases.getAllEmployees()
                )
        );
        streamObserver.onCompleted();
    }

    @Override
    public void getAllClients(Empty request, StreamObserver<AllClientsResponse> streamObserver) {
        streamObserver.onNext(
                clientsCollectionGrpcMapper.toProto(
                        adminCases.getAllClients()
                )
        );
        streamObserver.onCompleted();
    }
}