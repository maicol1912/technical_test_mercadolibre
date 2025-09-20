package com.mercadolibre.distributed_inventory.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Slf4j
@Configuration
@RequiredArgsConstructor
public class ResilienceConfig {

    private final CircuitBreakerRegistry circuitBreakerRegistry;

    @Bean(name = "inventoryCircuitBreaker")
    public CircuitBreaker inventoryCircuitBreaker() {
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("inventory-service");

        circuitBreaker.getEventPublisher().onStateTransition(event -> {
            log.warn("Inventory circuit breaker state transition: {} -> {}",
                    event.getStateTransition().getFromState(),
                    event.getStateTransition().getToState());
        });

        circuitBreaker.getEventPublisher().onCallNotPermitted(event -> {
            log.error("Inventory operation not permitted due to circuit breaker open state");
        });

        return circuitBreaker;
    }

    @Bean(name = "eventPublisherCircuitBreaker")
    public CircuitBreaker eventPublisherCircuitBreaker() {
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker("event-publisher");

        circuitBreaker.getEventPublisher().onStateTransition(event -> {
            log.warn("Event publisher circuit breaker state transition: {} -> {}",
                    event.getStateTransition().getFromState(),
                    event.getStateTransition().getToState());
        });

        return circuitBreaker;
    }
}
