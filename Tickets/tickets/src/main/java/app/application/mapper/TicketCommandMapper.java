package app.application.mapper;

import app.application.commands.TicketCreationCommand;
import app.application.mapper.base.CommandMapper;
import app.application.mapper.config.ApplicationMapperConfig;
import app.domain.model.Ticket;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(config = ApplicationMapperConfig.class)
public interface TicketCommandMapper extends CommandMapper<TicketCreationCommand, Ticket> {
    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "employeeUuid", ignore = true)
    @Mapping(target = "isClosed", constant = "false")
    Ticket toDomainFromCreation(TicketCreationCommand command);

}