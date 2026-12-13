package app.application.mapper.client;

import app.application.mapper.base.UserCommandMapper;
import app.application.mapper.config.ApplicationMapperConfig;
import app.application.cases.user.commands.EditCommand;
import app.application.cases.auth.commands.RegisterCommand;
import app.domain.model.Client;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = ApplicationMapperConfig.class)
public interface ClientCommandMapper extends UserCommandMapper<Client, RegisterCommand> {
    @Mapping(target = "role", constant = "CLIENT")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hashedPassword", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "lastConsult", ignore = true)
    @Mapping(source = "phone", target = "phoneNumber")
    @Mapping(target = "version", ignore = true)
    Client fromRegister(RegisterCommand command);

    @Mapping(target = "role", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hashedPassword", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "lastConsult", ignore = true)
    @Mapping(source = "phone", target = "phoneNumber")
    @Mapping(target = "version", ignore = true)
    Client fromEdit(EditCommand command);


}