    package app.infrastructure.redis.adapter.base;

    import app.domain.port.storage.base.BaseStorageRepository;
    import org.springframework.data.redis.core.RedisTemplate;

    import java.time.Duration;


    public abstract class BaseRedisAdapter<T> implements BaseStorageRepository<T> {
        private final RedisTemplate<String, T> redisTemplate;
        private final Duration ttl;

        public BaseRedisAdapter(RedisTemplate<String, T> redisTemplate, Duration ttl) {
            this.redisTemplate = redisTemplate;
            this.ttl = ttl;
        }

        public T getByKey(String key) {
            return redisTemplate.opsForValue().get(key);
        }

        public T getByKeyAndDelete(String key) {
            return redisTemplate.opsForValue().getAndDelete(key);
        }

        public void deleteCache(String key) {
            redisTemplate.delete(key);
        }

        public void putCache(String key, T value) {
            redisTemplate.opsForValue().set(key, value, ttl);
        }
    }