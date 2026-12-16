package app.api.grpc.mapper.collection;

import app.api.grpc.mapper.base.BaseCollectionGrpcMapper;
import app.api.grpc.mapper.config.GrpcMapperConfig;
import app.application.cases.user.results.ClientResult;
import app.generated.AllClientsResponse;
import app.generated.ClientDataResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = GrpcMapperConfig.class)
public interface ClientCollectionGrpcMapper extends BaseCollectionGrpcMapper<
        ClientResult,
        AllClientsResponse,
        ClientDataResponse> {

    @Override
    default AllClientsResponse toProto(List<ClientResult> result) {
        if (result == null) {
            return AllClientsResponse.getDefaultInstance();
        }
        return AllClientsResponse.newBuilder()
                .addAllItems(toResponseList(result))
                .build();
    }

    @Override
    @Mapping(source = "userResult", target = "userData")
    ClientDataResponse toResponse(ClientResult elem);

}