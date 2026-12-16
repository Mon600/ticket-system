package app.infrastructure.redis.adapter;

import app.infrastructure.redis.adapter.base.BaseRedisAdapter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;

@Repository("accessTokenRedisRepository")
public class AccessTokenRedisRepository extends BaseRedisAdapter<String> {
    public AccessTokenRedisRepository(
            StringRedisTemplate redisTemplate,
            @Value("${JWT_ACCESS_EXPIRED_AT_MINUTES}") int ttl) {
        super(redisTemplate, Duration.ofMinutes(ttl));
    }
}