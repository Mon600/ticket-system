package app.application.mapper.employee;

import app.application.cases.admin.commands.EmployeeRegisterCommand;
import app.application.cases.user.commands.EditCommand;
import app.application.mapper.base.UserCommandMapper;
import app.application.mapper.config.ApplicationMapperConfig;
import app.domain.model.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = ApplicationMapperConfig.class)
public interface EmployeeCommandMapper extends UserCommandMapper<Employee, EmployeeRegisterCommand> {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hashedPassword", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "phoneNumber", source = "phone")
    @Mapping(target = "version", ignore = true)
    Employee fromRegister(EmployeeRegisterCommand command);

    @Mapping(target = "role", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hashedPassword", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "phoneNumber", source = "phone")
    @Mapping(target = "version", ignore = true)
    Employee fromEdit(EditCommand command);
}