package com.mercadolibre.distributed_inventory.domain.event;

import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public abstract class DomainEvent {
    private final UUID eventId = UUID.randomUUID();
    private final Instant occurredOn = Instant.now();
    private final String eventType = this.getClass().getSimpleName();
}