package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.event;

import com.mercadolibre.distributed_inventory.domain.event.DomainEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SpringEventPublisher implements EventPublisherPort {

    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void publish(DomainEvent event) {
        log.debug("Publishing domain event: {}", event.getEventType());
        applicationEventPublisher.publishEvent(event);
    }

    @Override
    @Async
    public void publishAsync(DomainEvent event) {
        log.debug("Publishing domain event asynchronously: {}", event.getEventType());
        applicationEventPublisher.publishEvent(event);
    }
}