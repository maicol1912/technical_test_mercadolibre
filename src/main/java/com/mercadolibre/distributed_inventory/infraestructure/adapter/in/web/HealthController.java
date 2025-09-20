package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.web;

import com.mercadolibre.distributed_inventory.config.health.HealthAggregatorService;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Slf4j
@RestController
@RequestMapping("/api/v1/health")
@RequiredArgsConstructor
public class HealthController {

    private final HealthAggregatorService healthAggregatorService;

    @GetMapping
    public CompletableFuture<ResponseEntity<ApiResponse<Map<String, Object>>>> getHealth() {
        return healthAggregatorService.getAggregatedHealth()
                .thenApply(result -> {
                    Map<String, Object> response = Map.of(
                            "status", result.isOverallHealthy() ? "UP" : "DOWN",
                            "timestamp", result.getTimestamp(),
                            "details", result.getHealthResults()
                    );

                    HttpStatus status = result.isOverallHealthy() ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE;

                    return ResponseEntity.status(status)
                            .body(ApiResponse.success("Health check completed", response));
                })
                .exceptionally(throwable -> {
                    log.error("Health check failed", throwable);

                    Map<String, Object> errorResponse = Map.of(
                            "status", "DOWN",
                            "error", throwable.getMessage(),
                            "timestamp", java.time.LocalDateTime.now()
                    );

                    return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                            .body(ApiResponse.error(errorResponse.toString()));
                });
    }

    @GetMapping("/simple")
    public ResponseEntity<String> getSimpleHealth() {
        return healthAggregatorService.getAggregatedHealth()
                .thenApply(result -> result.isOverallHealthy() ?
                        ResponseEntity.ok("OK") :
                        ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("DOWN"))
                .join();
    }
}
