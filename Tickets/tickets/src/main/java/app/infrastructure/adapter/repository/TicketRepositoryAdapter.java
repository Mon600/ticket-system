package app.infrastructure.adapter.repository;

import app.domain.model.Ticket;
import app.domain.port.repository.TicketRepository;
import app.domain.exception.NotFoundException;
import app.infrastructure.persistence.entity.TicketEntity;
import app.infrastructure.persistence.mapper.TicketPersistenceMapper;
import app.infrastructure.persistence.repository.TicketJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class TicketRepositoryAdapter implements TicketRepository {
    private final TicketJpaRepository jpaRepository;
    private final TicketPersistenceMapper mapper;

    @Override
    public List<Ticket> findByStatus(Boolean status) {
        return jpaRepository.findAllByIsClosed(status).stream().map(mapper::toDomain).toList();
    }

    @Override
    public Ticket saveAndFlush(Ticket model) {
        return mapper.toDomain(jpaRepository.saveAndFlush(mapper.toEntity(model)));
    }

    @Override
    public Ticket findOneByStatus(Boolean status) {
        return jpaRepository.findFirstByIsClosedOrderByCreatedAtDesc(status)
                .map(mapper::toDomain)
                .orElseThrow(() ->
                        new NotFoundException("Not found")
                );
    }

    @Override
    public Ticket save(Ticket model) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(model)));
    }

    @Override
    public Ticket findById(UUID uuid) {
        return jpaRepository.findById(uuid)
                .map(mapper::toDomain)
                .orElseThrow(() ->
                        new NotFoundException("Not found")
                );
    }

    @Override
    public Ticket delete(UUID uuid) {
        TicketEntity existsEntity = jpaRepository.findById(uuid).orElseThrow(() ->
                new NotFoundException("Not found"));
        jpaRepository.delete(existsEntity);
        return mapper.toDomain(existsEntity);
    }
}