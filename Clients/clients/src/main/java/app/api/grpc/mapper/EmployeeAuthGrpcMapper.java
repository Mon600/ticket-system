package app.api.grpc.mapper;

import app.api.grpc.mapper.base.BaseAuthMapper;
import app.api.grpc.mapper.config.GrpcMapperConfig;
import app.application.cases.admin.commands.EmployeeRegisterCommand;
import app.generated.RegisterRequest;
import org.mapstruct.Mapper;

@Mapper(config = GrpcMapperConfig.class)
public interface EmployeeAuthGrpcMapper extends BaseAuthMapper<RegisterRequest, EmployeeRegisterCommand> {
}