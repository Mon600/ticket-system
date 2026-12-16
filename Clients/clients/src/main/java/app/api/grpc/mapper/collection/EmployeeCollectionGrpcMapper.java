package app.api.grpc.mapper.collection;

import app.api.grpc.mapper.base.BaseCollectionGrpcMapper;
import app.api.grpc.mapper.config.GrpcMapperConfig;
import app.application.cases.user.results.BaseUserResult;
import app.generated.AllEmployeesResponse;
import app.generated.DataResponse;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(config = GrpcMapperConfig.class)
public interface EmployeeCollectionGrpcMapper extends BaseCollectionGrpcMapper<
        BaseUserResult,
        AllEmployeesResponse,
        DataResponse> {

    @Override
    default AllEmployeesResponse toProto(List<BaseUserResult> result) {
        if (result == null) {
            return AllEmployeesResponse.getDefaultInstance();
        }
        return AllEmployeesResponse.newBuilder()
                .addAllItems(toResponseList(result))
                .build();
    }

    @Override
    DataResponse toResponse(BaseUserResult elem);

}