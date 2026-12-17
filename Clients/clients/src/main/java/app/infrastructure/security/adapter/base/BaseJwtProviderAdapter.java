package app.infrastructure.security.adapter.base;

import app.domain.model.Role;
import app.domain.model.base.BaseTokenModel;
import app.domain.port.security.TokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Getter
public abstract class BaseJwtProviderAdapter<T extends BaseTokenModel> implements TokenProvider<T> {
    private final SecretKey secretKey;
    private final int expiration;

    public BaseJwtProviderAdapter(String secretKey, int expiration) {
        this.secretKey = Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
        this.expiration = expiration;
    }

    protected Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    @Override
    public abstract T getToken(UUID subject, Role role);

    @Override
    public abstract void revokeToken(String token);

    @Override
    public abstract void revokeAll(UUID subject);

    @Override
    public Role getRole(String token) {
        Claims claims = getClaims(token);
        String roleName = claims.get("role", String.class);
        if (roleName == null) {
            return null;
        }
        return Role.valueOf(roleName);
    }

    @Override
    public abstract Boolean validateToken(String token);

    @Override
    public abstract T validateAndGetToken(String token);

    @Override
    public UUID getSubject(String token) {
        Claims claims = getClaims(token);
        return UUID.fromString(claims.getSubject());
    }

    @Override
    public String getJti(String token)
    {
        Claims claims = getClaims(token);
        return claims.getId();
    }
}