package app.infrastructure.security.adapter;

import app.domain.exceptions.InvalidDataException;
import app.domain.model.RefreshToken;
import app.domain.model.Role;
import app.infrastructure.persistence.adapter.RefreshTokenRepositoryAdapter;
import app.infrastructure.security.adapter.base.BaseJwtProviderAdapter;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

import static app.domain.util.TokenHasher.hashToken;

@Service
public class RefreshJwtProviderAdapter
        extends BaseJwtProviderAdapter<RefreshToken> {
    private final RefreshTokenRepositoryAdapter repository;

    public RefreshJwtProviderAdapter(
            @Value("${JWT_REFRESH_SECRET_KEY}")String secret,
            @Value("${JWT_REFRESH_EXPIRED_AT_DAYS}")int expiration,
            RefreshTokenRepositoryAdapter repository) {
        super(secret, expiration);
        this.repository = repository;
    }

    @Override
    public RefreshToken getToken(UUID subject, Role role) {
        Instant now = Instant.now();
        UUID jti = UUID.randomUUID();
        Instant expirationDate = now.plus(super.getExpiration(), ChronoUnit.DAYS);

        String token = Jwts.builder()
                .subject(subject.toString())
                .id(jti.toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(super.getExpiration(), ChronoUnit.DAYS)))
                .signWith(super.getSecretKey())
                .compact();
        RefreshToken refreshToken = new RefreshToken(jti, hashToken(token), role, subject, expirationDate, false);
        repository.save(refreshToken);
        refreshToken.setToken(token);
        return refreshToken;
    }

    @Override
    public void revokeToken(String token) {
        repository.deleteByHash(hashToken(token));
    }

    @Override
    public void revokeAll(UUID subject) {
        repository.deleteAllByUserId(subject);
    }

    @Override
    public Boolean validateToken(String token) {
        try {
            RefreshToken refreshToken = validateAndGetToken(token);
            return refreshToken == null;
        } catch (InvalidDataException e) {
            return false;
        }
    }
    
    @Override
    public RefreshToken validateAndGetToken(String token) {
        Claims claims = getClaims(token);
        RefreshToken existsToken = repository.findByHash(hashToken(token));
        if (existsToken.getExpiresAt() == null || !existsToken.getExpiresAt().isAfter(Instant.now())) {
            return null;
        }
        if (!existsToken.getSubject().equals(UUID.fromString(claims.getSubject()))) {
            return null;
        }
        existsToken.setToken(token);
        return existsToken;
    }
}