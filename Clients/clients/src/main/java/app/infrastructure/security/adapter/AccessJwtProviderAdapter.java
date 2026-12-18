package app.infrastructure.security.adapter;

import app.domain.model.AccessToken;
import app.domain.model.Role;
import app.infrastructure.redis.adapter.base.BaseRedisAdapter;
import app.infrastructure.security.adapter.base.BaseJwtProviderAdapter;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

import static app.domain.util.TokenHasher.hashToken;


@Service
public class AccessJwtProviderAdapter extends BaseJwtProviderAdapter<AccessToken> {
    private static final String redisPrefixOneToken = "access_token_jti:";
    private static final String redisPrefixAllTokens = "subject:";
    private final BaseRedisAdapter<String> redisAdapter;

    public AccessJwtProviderAdapter(
            @Value("${JWT_ACCESS_SECRET_KEY}")String secret,
            @Value("${JWT_ACCESS_EXPIRED_AT_MINUTES}")int expiration,
            @Qualifier("accessTokenRedisRepository") BaseRedisAdapter<String> redisAdapter
    ) {
        super(secret, expiration);
        this.redisAdapter = redisAdapter;
    }

    @Override
    public AccessToken getToken(UUID subject, Role role) {
        Instant now = Instant.now();
        UUID jti = UUID.randomUUID();
        Instant expirationTime = now.plus(super.getExpiration(), ChronoUnit.MINUTES);
        String token = Jwts.builder()
                .subject(subject.toString())
                .id(jti.toString())
                .claim("role", role.toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expirationTime))
                .signWith(super.getSecretKey())
                .compact();
        return new AccessToken(jti, token, role, subject, expirationTime);
    }

    @Override
    public void revokeToken(String token) {
        String jti = getJti(token);
        redisAdapter.putCache(buildKeyForOneToken(jti), Boolean.toString(false));
    }

    @Override
    public Boolean validateToken(String token) {
        return (validateAndGetToken(token) != null);
    }

    @Override
    public AccessToken validateAndGetToken(String token) {
        Claims claims = getClaims(token);
        Date expirationDate = claims.getExpiration();
        Role role = Role.valueOf(claims.get("role", String.class));
        UUID jti = UUID.fromString(claims.get("jti", String.class));
        Date issuedAtDate = claims.getIssuedAt();
        Instant issuedAt = issuedAtDate.toInstant();
        String invalidateTime = redisAdapter.getByKey(buildKeyForAllTokens(claims.getSubject()));
        if (invalidateTime != null && Instant.parse(invalidateTime).isAfter(issuedAt)) {
            return null;
        }
        if (redisAdapter.getByKey(buildKeyForOneToken(jti.toString())) != null) {
            return null;
        }
        UUID subject = UUID.fromString(claims.getSubject());
        return new AccessToken(jti, token, role, subject, expirationDate.toInstant());
    }

    @Override
    public void revokeAll(UUID subject) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        redisAdapter.putCache(buildKeyForAllTokens(subject.toString()), now.toString());
    }

    private String buildKeyForOneToken(String baseKey) {
        return redisPrefixOneToken + hashToken(baseKey);
    }

    private String buildKeyForAllTokens(String baseKey) { return redisPrefixAllTokens + hashToken(baseKey); }
}