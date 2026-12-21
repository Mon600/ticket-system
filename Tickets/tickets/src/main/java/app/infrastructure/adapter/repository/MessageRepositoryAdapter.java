package app.infrastructure.adapter.repository;

import app.domain.model.Message;
import app.domain.port.repository.MessageRepository;
import app.domain.exception.NotFoundException;
import app.infrastructure.persistence.entity.MessageEntity;
import app.infrastructure.persistence.mapper.MessagePersistenceMapper;
import app.infrastructure.persistence.repository.MessageJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class MessageRepositoryAdapter implements MessageRepository {
    private final MessageJpaRepository jpaRepository;
    private final MessagePersistenceMapper mapper;

    @Override
    public List<Message> findByTicketUuid(UUID ticketUuid) {
        return jpaRepository.findAllByTicketId(ticketUuid).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Message> findByTextAndTicketUuid(UUID ticketUuid, String text) {
        return jpaRepository.findAllByTicketIdAndTextContaining(ticketUuid, text).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Message save(Message model) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(model)));
    }

    @Override
    public Message findById(UUID uuid) {
        return jpaRepository.findById(uuid).map(mapper::toDomain).orElseThrow(() ->
                new NotFoundException("Not found")
        );
    }

    @Override
    public Message delete(UUID uuid) {
        MessageEntity existsMessage = jpaRepository.findById(uuid).orElseThrow(() ->
                new NotFoundException("Not found")
        );
        jpaRepository.delete(existsMessage);
        return mapper.toDomain(existsMessage);
    }
}