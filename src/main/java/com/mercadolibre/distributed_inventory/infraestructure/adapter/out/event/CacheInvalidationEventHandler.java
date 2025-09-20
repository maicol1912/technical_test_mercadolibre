package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.event;

import com.mercadolibre.distributed_inventory.domain.event.*;
import com.mercadolibre.distributed_inventory.domain.port.out.CachePort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class CacheInvalidationEventHandler {

    private final CachePort cachePort;

    @EventListener
    @Async
    public void handleInventoryUpdated(InventoryAdjustedEvent event) {
        invalidateInventoryCache(event.getProductId(), event.getStoreId());
    }

    @EventListener
    @Async
    public void handleStockReserved(StockReservedEvent event) {
        invalidateInventoryCache(event.getProductId(), event.getStoreId());
    }

    @EventListener
    @Async
    public void handleStockReleased(StockReleasedEvent event) {
        invalidateInventoryCache(event.getProductId(), event.getStoreId());
    }

    @EventListener
    @Async
    public void handleSaleConfirmed(SaleConfirmedEvent event) {
        invalidateInventoryCache(event.getProductId(), event.getStoreId());
    }

    @EventListener
    @Async
    public void handleInventoryRestocked(InventoryRestockedEvent event) {
        invalidateInventoryCache(event.getProductId(), event.getStoreId());
    }

    private void invalidateInventoryCache(UUID productId, UUID storeId) {
        String stockKey = "stock-availability::stock-" + storeId + "-" + productId;
        String inventoryKey = "inventory-item::inventory-" + storeId + "-" + productId;

        cachePort.evict(stockKey);
        cachePort.evict(inventoryKey);

        log.debug("Cache invalidated for product {} at store {}", productId, storeId);
    }
}