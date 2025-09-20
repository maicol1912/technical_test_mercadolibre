package com.mercadolibre.distributed_inventory.config.health;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class HealthAggregatorService {

    private final InventoryHealthIndicator inventoryHealthIndicator;

    public CompletableFuture<AggregatedHealthResult> getAggregatedHealth() {
        return CompletableFuture.supplyAsync(() -> {
            Map<String, Health> healthResults = new HashMap<>();
            boolean overallHealthy = true;

            try {
                CompletableFuture<Health> inventoryHealth = CompletableFuture
                        .supplyAsync(inventoryHealthIndicator::health);

                CompletableFuture.allOf(inventoryHealth)
                        .get(10, TimeUnit.SECONDS);

                healthResults.put("inventory", inventoryHealth.get());

                overallHealthy = healthResults.values().stream()
                        .allMatch(health -> health.getStatus().getCode().equals("UP"));

            } catch (Exception ex) {
                log.error("Health check aggregation failed", ex);
                overallHealthy = false;
            }

            return new AggregatedHealthResult(overallHealthy, healthResults, LocalDateTime.now());
        });
    }

    @Getter
    public static class AggregatedHealthResult {
        private final boolean overallHealthy;
        private final Map<String, Health> healthResults;
        private final LocalDateTime timestamp;

        public AggregatedHealthResult(boolean overallHealthy, Map<String, Health> healthResults, LocalDateTime timestamp) {
            this.overallHealthy = overallHealthy;
            this.healthResults = healthResults;
            this.timestamp = timestamp;
        }

    }
}