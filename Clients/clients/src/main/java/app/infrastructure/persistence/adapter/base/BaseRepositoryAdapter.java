package app.infrastructure.persistence.adapter.base;

import app.domain.model.base.BaseModel;
import app.domain.port.repository.base.BaseRepository;
import app.infrastructure.persistence.entity.base.BaseAuditableEntity;
import app.infrastructure.persistence.mapper.BasePersistenceMapper;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;


/**
 * Base adapter Datalayer <-> Domain
 * D - Domain model
 * ID - identification type
 * E - EntityType
 * M - Mapper class/interface
 * R - Repository class/interface
 * */

public class BaseRepositoryAdapter <
        D extends BaseModel,
        E extends BaseAuditableEntity,
        M extends BasePersistenceMapper<D, E>,
        R extends JpaRepository<E, UUID>> implements BaseRepository<D> {
    protected final R repository;
    protected final M mapper;

    public BaseRepositoryAdapter(R repository, M mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public void save(D model) {
        E entity = mapper.toEntity(model);
        repository.save(entity);
    }

    @Override
    public D saveAndFlush(D model) {
        E entity = mapper.toEntity(model);;
        E savedEntity = repository.saveAndFlush(entity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    public Optional<D> getById(UUID id) {
        Optional<E> entity = repository.findById(id);
        return entity.map(mapper::toDomain);
    }

    @Override
    public List<D> getAll() {
        List<E> entities = repository.findAll();
        return entities.stream().map(mapper::toDomain).toList();
    }

    @Override
    public void delete(D model) {
        E entity = mapper.toEntity(model);
        repository.delete(entity);
    }
}