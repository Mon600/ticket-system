package app.application.mapper;

import app.application.commands.MessageCreationCommand;
import app.application.mapper.base.CommandMapper;
import app.application.mapper.config.ApplicationMapperConfig;
import app.domain.model.Message;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.UUID;

@Mapper(config = ApplicationMapperConfig.class)
public interface MessageCommandMapper extends CommandMapper<MessageCreationCommand, Message> {
    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "ticketUuid", ignore = true)
    @Mapping(target = "userRole", source = "userRole")

    Message toDomainFromCreation(MessageCreationCommand command);
}