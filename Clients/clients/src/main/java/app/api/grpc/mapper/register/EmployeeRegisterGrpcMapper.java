package app.api.grpc.mapper.register;

import app.api.grpc.mapper.base.BaseRegisterGrpcMapper;
import app.api.grpc.mapper.config.GrpcMapperConfig;
import app.application.cases.admin.commands.EmployeeRegisterCommand;
import app.generated.EmployeeRegisterRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GrpcMapperConfig.class)
public interface EmployeeRegisterGrpcMapper extends BaseRegisterGrpcMapper<EmployeeRegisterRequest, EmployeeRegisterCommand> {
    @Override
    @Mapping(target = "email", source = "baseData.email")
    @Mapping(target = "name", source = "baseData.name")
    @Mapping(target = "surname", source = "baseData.surname")
    @Mapping(target = "phone", source = "baseData.phone")
    EmployeeRegisterCommand fromRegisterDto(EmployeeRegisterRequest request);
}