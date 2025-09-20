package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.cache;

import com.mercadolibre.distributed_inventory.domain.port.out.CachePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisCacheAdapter implements CachePort {

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public <T> void put(String key, T value, Duration ttl) {
        try {
            redisTemplate.opsForValue().set(key, value, ttl);
            log.debug("Cached value for key: {} with TTL: {}", key, ttl);
        } catch (Exception e) {
            log.warn("Failed to cache value for key: {}", key, e);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> Optional<T> get(String key, Class<T> type) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            if (value != null && type.isInstance(value)) {
                log.debug("Cache hit for key: {}", key);
                return Optional.of((T) value);
            }
        } catch (Exception e) {
            log.warn("Failed to get cached value for key: {}", key, e);
        }
        log.debug("Cache miss for key: {}", key);
        return Optional.empty();
    }

    @Override
    public void evict(String key) {
        try {
            redisTemplate.delete(key);
            log.debug("Evicted cache for key: {}", key);
        } catch (Exception e) {
            log.warn("Failed to evict cache for key: {}", key, e);
        }
    }

    @Override
    public void evictPattern(String pattern) {
        try {
            redisTemplate.delete(redisTemplate.keys(pattern));
            log.debug("Evicted cache for pattern: {}", pattern);
        } catch (Exception e) {
            log.warn("Failed to evict cache for pattern: {}", pattern, e);
        }
    }

    @Override
    public void clear() {
        try {
            redisTemplate.getConnectionFactory().getConnection().flushAll();
            log.info("Cleared all cache");
        } catch (Exception e) {
            log.warn("Failed to clear cache", e);
        }
    }
}