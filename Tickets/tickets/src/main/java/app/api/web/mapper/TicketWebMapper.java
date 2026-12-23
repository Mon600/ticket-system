package app.api.web.mapper;


import app.api.web.dto.UserData;
import app.api.web.dto.request.CreateTicketRequest;
import app.api.web.dto.request.EditTicketRequest;
import app.api.web.dto.request.MessageRequest;
import app.api.web.dto.response.TicketResponse;
import app.api.web.mapper.base.BaseWebMapper;
import app.api.web.mapper.config.WebMapperConfig;
import app.application.commands.MessageCreationCommand;
import app.application.commands.TicketCreationCommand;
import app.application.commands.TicketEditCommand;
import app.domain.model.Ticket;
import app.domain.model.enums.Cause;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

@Mapper(config = WebMapperConfig.class, uses = MessageWebMapper.class)
public abstract class TicketWebMapper implements BaseWebMapper<TicketResponse, Ticket> {
    @Autowired
    protected MessageWebMapper messageWebMapper;

    @Override
    public abstract TicketResponse toResponse(Ticket domain);

    @Mapping(target = "clientUuid", source = "userData.userId")
    @Mapping(
            target = "message",
            expression = "java(messageWebMapper.toCreationCommand(request.message().text(), userData))"
    )
    public abstract TicketCreationCommand toCreationCommand(CreateTicketRequest request, UserData userData);

    @Mapping(target = "ticketUuid", source = "ticketUuid")
    public abstract TicketEditCommand toEditCommand(EditTicketRequest request, UUID ticketUuid);

    private Cause stringToCause(String cause) {
        return Cause.valueOf(cause.trim().toUpperCase());
    }
}