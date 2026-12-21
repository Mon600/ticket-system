package app.domain.port.repository;

import app.domain.model.Message;
import app.domain.port.repository.base.BaseRepository;

import java.util.List;
import java.util.UUID;

public interface MessageRepository extends BaseRepository<Message> {
    List<Message> findByTicketUuid(UUID ticketUuid);
    List<Message> findByTextAndTicketUuid(UUID ticketUuid, String text);
}