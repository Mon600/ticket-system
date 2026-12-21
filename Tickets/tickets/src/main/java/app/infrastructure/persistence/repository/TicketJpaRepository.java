package app.infrastructure.persistence.repository;

import app.infrastructure.persistence.entity.TicketEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TicketJpaRepository extends JpaRepository<TicketEntity, UUID> {
    List<TicketEntity> findAllByIsClosed(Boolean isClosed);
    Optional<TicketEntity> findFirstByIsClosedOrderByCreatedAtDesc(Boolean isClosed);
}