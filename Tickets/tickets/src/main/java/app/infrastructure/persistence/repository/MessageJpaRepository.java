package app.infrastructure.persistence.repository;

import app.infrastructure.persistence.entity.MessageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MessageJpaRepository extends JpaRepository<MessageEntity, UUID> {
    List<MessageEntity> findAllByTicketIdAndTextContaining(UUID ticketUuid, String text);
    List<MessageEntity> findAllByTicketId(UUID ticketUuid);
}