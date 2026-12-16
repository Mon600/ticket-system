package app.infrastructure.persistence.adapter;

import app.infrastructure.redis.adapter.base.BaseRedisAdapter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.Duration;

@Repository("resetTokenRedisRepository")
public class ResetTokenRedisRepository extends BaseRedisAdapter<String> {
    public ResetTokenRedisRepository(
            StringRedisTemplate stringRedisTemplate,
            @Value("${TTL_RESET_TOKEN_CACHE_AT_MINUTES}") int ttlMinutes
    ) {
        super(stringRedisTemplate, Duration.ofMinutes(ttlMinutes));
    }
}