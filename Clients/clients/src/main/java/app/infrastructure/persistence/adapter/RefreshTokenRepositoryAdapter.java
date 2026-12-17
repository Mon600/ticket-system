package app.infrastructure.persistence.adapter;

import app.domain.model.RefreshToken;
import app.domain.port.repository.RefreshTokenRepository;
import app.infrastructure.persistence.adapter.base.BaseRepositoryAdapter;
import app.infrastructure.persistence.entity.RefreshTokenEntity;
import app.infrastructure.persistence.jpa.RefreshTokenJpaRepository;
import app.infrastructure.persistence.mapper.RefreshTokenPersistenceMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class RefreshTokenRepositoryAdapter
        extends BaseRepositoryAdapter <RefreshToken,
        RefreshTokenEntity,
        RefreshTokenPersistenceMapper,
        RefreshTokenJpaRepository> implements RefreshTokenRepository {

    public RefreshTokenRepositoryAdapter(RefreshTokenJpaRepository repository, RefreshTokenPersistenceMapper mapper) {
        super(repository, mapper);
    }

    @Override
    public RefreshToken findByHash(String token) {
        Optional<RefreshTokenEntity> entityOpt = repository.findTokenByHashedTokenAndRevokedFalse(token);
        return entityOpt.map(mapper::toDomain).orElse(null);
    }

    @Override
    public void deleteByHash(String token) {
        repository.deleteTokenByHashedTokenAndRevokedFalse(token);
    }


    @Override
    public void deleteAllByUserId(UUID userId) {repository.deleteAllByUserId(userId);}
}