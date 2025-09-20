package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.event;


import com.mercadolibre.distributed_inventory.domain.event.DomainEvent;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public interface EventPublisherPort {

    void publish(DomainEvent event);

    void publishAsync(DomainEvent event);
}