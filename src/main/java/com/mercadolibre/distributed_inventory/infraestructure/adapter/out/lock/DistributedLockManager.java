package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.lock;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class DistributedLockManager {

    private final RedisTemplate<String, String> redisTemplate;
    private static final String LOCK_PREFIX = "inventory_lock:";

    private final ThreadLocal<String> currentLockValue = new ThreadLocal<>();

    public boolean acquireLock(String key, Duration waitTimeout, Duration leaseTime) {
        String lockKey = LOCK_PREFIX + key;
        String lockValue = UUID.randomUUID().toString();

        long waitTimeoutMs = waitTimeout.toMillis();
        long leaseTimeMs = leaseTime.toMillis();
        long startTime = System.currentTimeMillis();
        long retryInterval = Math.min(100, waitTimeoutMs / 10);

        log.debug("Attempting to acquire lock for key: {} with wait timeout: {}ms, lease time: {}ms",
                key, waitTimeoutMs, leaseTimeMs);

        while (System.currentTimeMillis() - startTime < waitTimeoutMs) {
            Boolean acquired = redisTemplate.opsForValue()
                    .setIfAbsent(lockKey, lockValue, Duration.ofMillis(leaseTimeMs));

            if (Boolean.TRUE.equals(acquired)) {
                currentLockValue.set(lockValue);
                log.debug("Lock acquired for key: {} with value: {} after {}ms",
                        key, lockValue, System.currentTimeMillis() - startTime);
                return true;
            }

            try {
                Thread.sleep(retryInterval);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Thread interrupted while waiting for lock: {}", key);
                return false;
            }
        }

        log.debug("Failed to acquire lock for key: {} after {}ms", key, waitTimeoutMs);
        return false;
    }

    public boolean acquireLock(String key, Duration timeout) {
        Duration waitTime = timeout.multipliedBy(8).dividedBy(10);
        Duration leaseTime = timeout.dividedBy(5);

        if (leaseTime.getSeconds() < 5) {
            leaseTime = Duration.ofSeconds(5);
        }

        return acquireLock(key, waitTime, leaseTime);
    }

    public void releaseLock(String key) {
        String lockKey = LOCK_PREFIX + key;
        String lockValue = currentLockValue.get();

        if (lockValue == null) {
            log.warn("No lock value found for key: {} - lock may have expired or was not acquired by this thread", key);
            return;
        }

        try {
            String luaScript = """
                if redis.call('get', KEYS[1]) == ARGV[1] then
                    return redis.call('del', KEYS[1])
                else
                    return 0
                end
                """;

            Long result = redisTemplate.execute(
                    new DefaultRedisScript<>(luaScript, Long.class),
                    Collections.singletonList(lockKey),
                    lockValue
            );

            if (result != null && result == 1) {
                log.debug("Lock released successfully for key: {} with value: {}", key, lockValue);
            } else {
                log.warn("Lock was not released - it may have expired or been acquired by another process. Key: {}, Value: {}",
                        key, lockValue);
            }
        } catch (Exception e) {
            log.error("Error releasing lock for key: {} with value: {}", key, lockValue, e);
        } finally {
            currentLockValue.remove();
        }
    }

    public boolean isLockActive(String key) {
        String lockKey = LOCK_PREFIX + key;
        String lockValue = currentLockValue.get();

        if (lockValue == null) {
            return false;
        }

        try {
            String currentValue = redisTemplate.opsForValue().get(lockKey);
            return lockValue.equals(currentValue);
        } catch (Exception e) {
            log.error("Error checking lock status for key: {}", key, e);
            return false;
        }
    }
}