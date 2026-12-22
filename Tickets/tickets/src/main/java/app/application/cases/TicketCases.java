package app.application.cases;

import app.application.commands.MessageCreationCommand;
import app.application.commands.TicketCreationCommand;
import app.application.commands.TicketEditCommand;
import app.application.mapper.base.CommandMapper;
import app.domain.model.Message;
import app.domain.model.Ticket;
import app.domain.service.MessageService;
import app.domain.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TicketCases {
    private final MessageCases messageCases;
    private final TicketService ticketService;
    private final CommandMapper<TicketCreationCommand, Ticket> ticketCommandMapper;

    @Transactional(rollbackFor = Exception.class)
    public Ticket create(TicketCreationCommand command) {
        MessageCreationCommand messageCreationCommand = command.message();
        Ticket ticket = ticketService.create(ticketCommandMapper.toDomainFromCreation(command));
        System.out.println(ticket.getCreatedAt());
        messageCases.create(messageCreationCommand, ticket.getId());
        return ticket;
    }

    @Transactional(rollbackFor = Exception.class)
    public Ticket edit(TicketEditCommand command) {
        return ticketService.edit(command.ticketUuid(), command.title(), command.cause(), command.isClosed());
    }

    @Transactional(rollbackFor = Exception.class, readOnly = true)
    public Ticket get(UUID ticketUuid) {
        return ticketService.get(ticketUuid);
    }

    @Transactional(rollbackFor = Exception.class, readOnly = true)
    public List<Ticket> getAllByStatus(Boolean isClosed) {
        return ticketService.getAllTicketsByStatus(isClosed);
    }

    @Transactional(rollbackFor = Exception.class, readOnly = true)
    public Ticket getOneByStatus(Boolean isClosed) {
        return ticketService.getLastByStatus(isClosed);
    }

    @Transactional(rollbackFor = Exception.class)
    public Ticket delete(UUID ticketUuid) {
        return ticketService.delete(ticketUuid);
    }


}