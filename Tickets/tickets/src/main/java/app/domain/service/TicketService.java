package app.domain.service;

import app.domain.model.Message;
import app.domain.model.Ticket;
import app.domain.port.repository.MessageRepository;
import app.domain.port.repository.TicketRepository;
import lombok.AllArgsConstructor;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
public class TicketService {
    private final TicketRepository ticketRepository;
    private final MessageRepository messageRepository;

    public Ticket create(Ticket ticket, Message message) {
        Ticket savedTicket = ticketRepository.save(ticket);
        message.setTicketUuid(savedTicket.getId());
        Message savedMessage = messageRepository.save(message);
        savedTicket.addMessage(savedMessage.getId());
        return ticketRepository.save(savedTicket);
    }

    public Ticket edit(UUID ticketId, Boolean status) {
        Ticket existsTicket = ticketRepository.findById(ticketId);
        existsTicket.setIsClosed(status);
        return ticketRepository.save(existsTicket);
    }

    public Ticket delete(UUID ticketId) {
        return ticketRepository.delete(ticketId);
    }

    public List<Ticket> getAllTicketsByStatus(Boolean status) {
        return ticketRepository.findByStatus(status);
    }

    public Ticket getLastByStatus(Boolean status) {
        return ticketRepository.findOneByStatus(status);
    }
}