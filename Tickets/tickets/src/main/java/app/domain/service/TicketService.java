package app.domain.service;

import app.domain.model.Message;
import app.domain.model.Ticket;
import app.domain.model.enums.Cause;
import app.domain.port.repository.MessageRepository;
import app.domain.port.repository.TicketRepository;
import lombok.AllArgsConstructor;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
public class TicketService {
    private final TicketRepository ticketRepository;

    public Ticket get(UUID ticketUuid) {
        return ticketRepository.findById(ticketUuid);
    }

    public Ticket create(Ticket ticket) {
        return ticketRepository.saveAndFlush(ticket);
    }

    public Ticket edit(UUID ticketId, String title, Cause cause, Boolean status) {
        Ticket existsTicket = ticketRepository.findById(ticketId);
        existsTicket.setTitle(title);
        existsTicket.setCause(cause);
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