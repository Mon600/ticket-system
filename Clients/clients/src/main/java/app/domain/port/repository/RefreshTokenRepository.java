package app.domain.port.repository;

import app.domain.model.RefreshToken;
import app.domain.port.repository.base.BaseRepository;

import java.util.UUID;

public interface RefreshTokenRepository extends BaseRepository<RefreshToken> {
    RefreshToken findByHash(String token);
    void deleteByHash(String token);
    void deleteAllByUserId(UUID userId);
}