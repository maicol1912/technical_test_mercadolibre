package com.mercadolibre.distributed_inventory.config.health;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


@Slf4j
@Component("inventoryHealth")
@RequiredArgsConstructor
public class InventoryHealthIndicator implements HealthIndicator {

    private final DataSource dataSource;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public Health health() {
        try {
            Health.Builder healthBuilder = Health.up();
            boolean isHealthy = true;
            Map<String, Object> details = new HashMap<>();

            DatabaseHealthResult dbHealth = checkDatabaseHealth();
            details.put("database", dbHealth.toMap());
            if (!dbHealth.isHealthy()) {
                isHealthy = false;
                healthBuilder = Health.down();
            }

            RedisHealthResult redisHealth = checkRedisHealth();
            details.put("redis", redisHealth.toMap());
            if (!redisHealth.isHealthy()) {
                isHealthy = false;
                healthBuilder = Health.down();
            }

            details.put("timestamp", LocalDateTime.now());
            details.put("status", isHealthy ? "UP" : "DOWN");
            details.put("checks", List.of("database", "redis"));

            return healthBuilder.withDetails(details).build();

        } catch (Exception ex) {
            log.error("Health check failed with exception", ex);
            return Health.down(ex)
                    .withDetail("error", ex.getMessage())
                    .withDetail("timestamp", LocalDateTime.now())
                    .build();
        }
    }

    private DatabaseHealthResult checkDatabaseHealth() {
        try {
            long startTime = System.currentTimeMillis();

            try (Connection connection = dataSource.getConnection()) {
                boolean isValid = connection.isValid(5);
                long responseTime = System.currentTimeMillis() - startTime;

                if (!isValid)  {
                    return DatabaseHealthResult.unhealthy("Database connection invalid", responseTime);
                }

                try (var stmt = connection.prepareStatement("SELECT COUNT(*) FROM stores")) {
                    var rs = stmt.executeQuery();
                    rs.next();
                    int storeCount = rs.getInt(1);

                    return DatabaseHealthResult.healthy(responseTime, storeCount);
                }
            }
        } catch (SQLException ex) {
            log.error("Database health check failed", ex);
            return DatabaseHealthResult.unhealthy("Database connection failed: " + ex.getMessage(), -1);
        }
    }

    private RedisHealthResult checkRedisHealth() {
        try {
            long startTime = System.currentTimeMillis();

            String testKey = "health:check:" + UUID.randomUUID();
            String testValue = "test-" + LocalDateTime.now();

            redisTemplate.opsForValue().set(testKey, testValue);
            String retrievedValue = (String) redisTemplate.opsForValue().get(testKey);
            redisTemplate.delete(testKey);

            long responseTime = System.currentTimeMillis() - startTime;

            if (!testValue.equals(retrievedValue)) {
                return RedisHealthResult.unhealthy("Redis read/write test failed", responseTime);
            }

            try {
                var info = redisTemplate.getConnectionFactory().getConnection().info();
                Map<String, String> props = info.entrySet()
                .stream()
                .collect(Collectors.toMap(
                        e -> e.getKey().toString(),
                        e -> e.getValue().toString()));

                return RedisHealthResult.healthy(responseTime, props);


            } catch (Exception ex) {
                return RedisHealthResult.healthy(responseTime, Map.of("info", "unavailable"));
            }

        } catch (Exception ex) {
            log.error("Redis health check failed", ex);
            return RedisHealthResult.unhealthy("Redis connection failed: " + ex.getMessage(), -1);
        }
    }

    private static class DatabaseHealthResult {
        private final boolean healthy;
        private final String message;
        private final long responseTimeMs;
        private final Integer entityCount;

        public DatabaseHealthResult(boolean healthy, String message, long responseTimeMs, Integer entityCount) {
            this.healthy = healthy;
            this.message = message;
            this.responseTimeMs = responseTimeMs;
            this.entityCount = entityCount;
        }

        public static DatabaseHealthResult healthy(long responseTime, int entityCount) {
            return new DatabaseHealthResult(true, "Database connection successful", responseTime, entityCount);
        }

        public static DatabaseHealthResult unhealthy(String message, long responseTime) {
            return new DatabaseHealthResult(false, message, responseTime, null);
        }

        public boolean isHealthy() { return healthy; }

        public Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            map.put("status", healthy ? "UP" : "DOWN");
            map.put("message", message);
            map.put("responseTimeMs", responseTimeMs);
            if (entityCount != null) {
                map.put("entityCount", entityCount);
            }
            return map;
        }
    }

    private static class RedisHealthResult {
        private final boolean healthy;
        private final String message;
        private final long responseTimeMs;
        private final Map<String, String> info;

        public RedisHealthResult(boolean healthy, String message, long responseTimeMs, Map<String, String> info) {
            this.healthy = healthy;
            this.message = message;
            this.responseTimeMs = responseTimeMs;
            this.info = info;
        }

        public static RedisHealthResult healthy(long responseTime, Map<String, String> info) {
            return new RedisHealthResult(true, "Redis connection successful", responseTime, info);
        }

        public static RedisHealthResult unhealthy(String message, long responseTime) {
            return new RedisHealthResult(false, message, responseTime, Map.of());
        }

        public boolean isHealthy() { return healthy; }

        public Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            map.put("status", healthy ? "UP" : "DOWN");
            map.put("message", message);
            map.put("responseTimeMs", responseTimeMs);
            return map;
        }
    }

    private static class BusinessHealthResult {
        private final boolean healthy;
        private final List<String> errors;
        private final List<String> warnings;
        private final Map<String, Object> metrics;

        public BusinessHealthResult(boolean healthy, List<String> errors, List<String> warnings, Map<String, Object> metrics) {
            this.healthy = healthy;
            this.errors = errors;
            this.warnings = warnings;
            this.metrics = metrics;
        }

        public static BusinessHealthResult error(String error) {
            return new BusinessHealthResult(false, List.of(error), List.of(), Map.of());
        }

        public boolean isHealthy() { return healthy; }

        public Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            map.put("status", healthy ? "UP" : "DOWN");
            if (!errors.isEmpty()) {
                map.put("errors", errors);
            }
            if (!warnings.isEmpty()) {
                map.put("warnings", warnings);
            }
            map.put("metrics", metrics);
            return map;
        }
    }

    private static class SystemHealthResult {
        private final boolean healthy;
        private final Map<String, Object> metrics;
        private final List<String> warnings;

        public SystemHealthResult(boolean healthy, Map<String, Object> metrics, List<String> warnings) {
            this.healthy = healthy;
            this.metrics = metrics;
            this.warnings = warnings;
        }

        public boolean isHealthy() { return healthy; }

        public Map<String, Object> toMap() {
            Map<String, Object> map = new HashMap<>();
            map.put("status", healthy ? "UP" : "DOWN");
            map.put("metrics", metrics);
            if (!warnings.isEmpty()) {
                map.put("warnings", warnings);
            }
            return map;
        }
    }

    private static class InventoryInconsistency {
        private final UUID productId;
        private final UUID storeId;
        private final String description;

        public InventoryInconsistency(UUID productId, UUID storeId, String description) {
            this.productId = productId;
            this.storeId = storeId;
            this.description = description;
        }

        @Override
        public String toString() {
            return String.format("Product %s at Store %s: %s", productId, storeId, description);
        }
    }
}