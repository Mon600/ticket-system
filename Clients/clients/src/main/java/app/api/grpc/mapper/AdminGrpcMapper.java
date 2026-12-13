package app.api.grpc.mapper;

import app.api.grpc.mapper.base.BaseAuthMapper;
import app.api.grpc.mapper.config.GrpcMapperConfig;
import app.application.cases.admin.commands.EmployeeRegisterCommand;
import app.domain.model.Role;
import app.generated.EmployeeRegisterRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ValueMapping;

@Mapper(config = GrpcMapperConfig.class)
public interface AdminGrpcMapper extends BaseAuthMapper<EmployeeRegisterRequest, EmployeeRegisterCommand> {

    @Mapping(target = "email", source = "baseData.email")
    @Mapping(target = "name", source = "baseData.name")
    @Mapping(target = "surname", source = "baseData.surname")
    @Mapping(target = "phone", source = "baseData.phone")
    @Mapping(target = "role", source = "role")
    EmployeeRegisterCommand fromRegisterDto(EmployeeRegisterRequest dto);

    @ValueMapping(target = org.mapstruct.MappingConstants.THROW_EXCEPTION, source = "UNRECOGNIZED")
    Role mapRole(app.generated.Role protoRole);
}