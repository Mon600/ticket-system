package app.api.grpc.mapper.register;

import app.api.grpc.mapper.base.BaseRegisterGrpcMapper;
import app.api.grpc.mapper.config.GrpcMapperConfig;
import app.application.cases.auth.commands.RegisterCommand;
import app.generated.RegisterRequest;
import org.mapstruct.Mapper;

@Mapper(config = GrpcMapperConfig.class)
public interface ClientRegisterGrpcMapper extends BaseRegisterGrpcMapper<RegisterRequest, RegisterCommand> {
}