package app.application.mapper.client;

import app.application.cases.auth.commands.RegisterCommand;
import app.application.mapper.base.RegisterCommandMapper;
import app.application.mapper.config.ApplicationMapperConfig;
import app.domain.model.Client;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = ApplicationMapperConfig.class)
public interface ClientRegisterCommandMapper extends RegisterCommandMapper<Client, RegisterCommand> {
    @Override
    @Mapping(source = "phone", target = "phoneNumber")
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "hashedPassword", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "role", constant = "CLIENT")
    @Mapping(target = "lastConsult", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Client fromRegister(RegisterCommand command);
}