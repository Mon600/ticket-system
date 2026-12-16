package app.application.mapper.admin;

import app.application.cases.admin.commands.EmployeeRegisterCommand;
import app.application.mapper.base.RegisterCommandMapper;
import app.application.mapper.config.ApplicationMapperConfig;
import app.domain.model.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = ApplicationMapperConfig.class)
public interface AdminCommandMapper extends RegisterCommandMapper<Employee, EmployeeRegisterCommand> {
    @Override
    @Mapping(source = "phone", target = "phoneNumber")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hashedPassword", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Employee fromRegister(EmployeeRegisterCommand command);
}