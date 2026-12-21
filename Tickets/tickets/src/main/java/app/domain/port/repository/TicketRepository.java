package app.domain.port.repository;

import app.domain.model.Ticket;
import app.domain.port.repository.base.BaseRepository;

import java.util.List;

public interface TicketRepository extends BaseRepository<Ticket> {
    List<Ticket> findByStatus(Boolean status);
    Ticket findOneByStatus(Boolean status);
}