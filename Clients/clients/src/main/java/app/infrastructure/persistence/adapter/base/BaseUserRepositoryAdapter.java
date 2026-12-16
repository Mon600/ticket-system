package app.infrastructure.persistence.adapter.base;

import app.domain.model.base.BaseUserModel;
import app.domain.port.repository.base.BaseUserRepository;
import app.infrastructure.persistence.entity.base.BaseUserEntity;
import app.infrastructure.persistence.jpa.base.EmailSearchableRepository;
import app.infrastructure.persistence.mapper.BaseUserPersistenceMapper;

import java.util.Optional;

/**
 * Adapter for users Datalayer <-> Domain
 * D - Domain model
 * ID - identification type
 * E - EntityType
 * M - Mapper class/interface
 * R - Repository class/interface
 * */

public class BaseUserRepositoryAdapter<
        D extends BaseUserModel,
        E extends BaseUserEntity,
        M extends BaseUserPersistenceMapper<D, E>,
        R extends EmailSearchableRepository<E>>
        extends BaseRepositoryAdapter<D, E, M, R>
        implements BaseUserRepository<D> {


    public BaseUserRepositoryAdapter(R repository, M mapper) {
        super(repository, mapper);
    }

    public Optional<D> getByEmail(String email) {
        Optional<E> entity = repository.findByEmail(email);
        return entity.map(mapper::toDomain);
    }
}