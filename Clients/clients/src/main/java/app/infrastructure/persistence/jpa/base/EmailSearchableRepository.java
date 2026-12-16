package app.infrastructure.persistence.jpa.base;

import app.infrastructure.persistence.entity.base.BaseUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.Optional;
import java.util.UUID;

@NoRepositoryBean
public interface EmailSearchableRepository<E extends BaseUserEntity> extends JpaRepository<E, UUID> {
    Optional<E> findByEmail(String email);
}