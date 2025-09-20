package com.mercadolibre.distributed_inventory.application.service;

import com.mercadolibre.distributed_inventory.domain.event.*;
import com.mercadolibre.distributed_inventory.domain.exception.*;
import com.mercadolibre.distributed_inventory.domain.model.*;
import com.mercadolibre.distributed_inventory.domain.port.in.InventoryUseCase;
import com.mercadolibre.distributed_inventory.domain.port.out.InventoryRepositoryPort;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.event.EventPublisherPort;
import com.mercadolibre.distributed_inventory.shared.annotation.DistributedLock;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@AllArgsConstructor
public class InventoryService implements InventoryUseCase {
    private final InventoryRepositoryPort inventoryRepositoryPort;
    private final EventPublisherPort eventPublisher;

    @Override
    @Transactional
    @DistributedLock(key = "'adjust-inventory-' + #storeId + '-' + #productId")
    @Retry(name = "inventory-operation", fallbackMethod = "adjustStockFallback")
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "adjustStockFallback")
    public InventoryItem adjustStock(UUID storeId, UUID productId, int qty,
                                     String actor, String referenceId) {
        log.info("Adjusting stock for product {} at store {} by quantity {} by {}",
                productId, storeId, qty, actor);

        try {
            InventoryItem inventory = this.inventoryRepositoryPort
                    .findByProductIdAndStoreIdWithLock(productId, storeId)
                    .orElseGet(() -> this.createNewInventoryItem(productId, storeId));

            int previousQuantity = inventory.getOnHand();

            inventory.adjustStock(qty, actor, referenceId);

            if (!inventory.isConsistent()) {
                throw new InventoryInconsistencyException(
                        "Inventory state inconsistent after adjustment", productId, storeId);
            }

            InventoryItem savedInventory = this.inventoryRepositoryPort.saveWithLock(inventory);

            InventoryTransaction transaction = InventoryTransaction.builder()
                    .inventoryItemId(savedInventory.getId())
                    .productId(productId)
                    .storeId(storeId)
                    .type(qty > 0 ? InventoryTransaction.TransactionType.ADJUST_INCREASE :
                            InventoryTransaction.TransactionType.ADJUST_DECREASE)
                    .quantity(Math.abs(qty))
                    .balanceAfter(savedInventory.getOnHand())
                    .actor(actor)
                    .referenceId(referenceId)
                    .notes(String.format("Stock adjustment: %+d units", qty))
                    .createdAt(LocalDateTime.now())
                    .build();

            this.inventoryRepositoryPort.saveTransaction(transaction);

            this.publishInventoryEvent(new InventoryAdjustedEvent(
                    productId, storeId, previousQuantity, savedInventory.getOnHand(),
                    qty, actor, referenceId));

            log.info("Stock adjusted successfully. Previous: {}, Current: {}, Adjustment: {}",
                    previousQuantity, savedInventory.getOnHand(), qty);

            return savedInventory;

        } catch (IllegalStateException e) {
            log.error("Invalid stock adjustment for product {} at store {}: {}",
                    productId, storeId, e.getMessage());
            throw new InventoryOperationException("Invalid stock adjustment: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Failed to adjust stock for product {} at store {}: {}",
                    productId, storeId, e.getMessage(), e);
            throw new InventoryOperationException("Stock adjustment failed", e);
        }
    }

    @Override
    @Transactional
    @DistributedLock(key = "'restock-inventory-' + #storeId + '-' + #productId")
    @Retry(name = "inventory-operation", fallbackMethod = "restockFallback")
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "restockFallback")
    public InventoryItem restock(UUID storeId, UUID productId, int qty, String actor,String referenceId) {
        log.info("Restocking {} units of product {} at store {} by {}",
                qty, productId, storeId, actor);

        try {
            if (qty <= 0) {
                throw new IllegalArgumentException("Restock quantity must be positive");
            }

            InventoryItem inventory = this.inventoryRepositoryPort
                    .findByProductIdAndStoreIdWithLock(productId, storeId)
                    .orElseGet(() -> createNewInventoryItem(productId, storeId));

            int previousQuantity = inventory.getOnHand();

            inventory.addStock(qty);
            InventoryItem savedInventory = this.inventoryRepositoryPort.saveWithLock(inventory);

            InventoryTransaction transaction = InventoryTransaction.builder()
                    .inventoryItemId(savedInventory.getId())
                    .productId(productId)
                    .storeId(storeId)
                    .type(InventoryTransaction.TransactionType.RESTOCK)
                    .quantity(qty)
                    .balanceAfter(savedInventory.getOnHand())
                    .actor(actor)
                    .referenceId(referenceId)
                    .referenceId("RESTOCK-" + UUID.randomUUID().toString().substring(0, 8))
                    .notes("Stock replenishment")
                    .createdAt(LocalDateTime.now())
                    .build();

            this.inventoryRepositoryPort.saveTransaction(transaction);

            this.publishInventoryEvent(new InventoryRestockedEvent(
                    productId, storeId, previousQuantity, savedInventory.getOnHand(), qty, actor));

            log.info("Restock completed successfully. Previous: {}, Current: {}, Added: {}",
                    previousQuantity, savedInventory.getOnHand(), qty);

            return savedInventory;

        } catch (IllegalArgumentException e) {
            log.warn("Invalid restock parameters for product {} at store {}: {}",
                    productId, storeId, e.getMessage());
            throw new InventoryOperationException("Invalid restock parameters: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Failed to restock product {} at store {}: {}",
                    productId, storeId, e.getMessage(), e);
            throw new InventoryOperationException("Restock failed", e);
        }
    }

    @Override
    @CircuitBreaker(name = "inventory-service")
    public StockAvailability getStockAvailability(UUID productId, UUID storeId) {
        return this.inventoryRepositoryPort.getStockAvailability(productId,storeId);
    }

    @Override
    @CircuitBreaker(name = "inventory-service")
    public List<InventoryItem> listInventoryByStore(UUID storeId) {
        return this.inventoryRepositoryPort.listInventoryByStore(storeId);
    }

    @Override
    @CircuitBreaker(name = "inventory-service")
    public List<InventoryItem> listLowStockItems(UUID storeId, int threshold) {
        return this.inventoryRepositoryPort.findLowStockItemsOrdered(storeId,threshold);
    }

    @CircuitBreaker(name = "event-publisher", fallbackMethod = "eventPublishFallback")
    private void publishInventoryEvent(DomainEvent event) {
        try {
            eventPublisher.publish(event);
        } catch (Exception e) {
            log.warn("Failed to publish inventory event: {}, will be handled by fallback", e.getMessage());
            throw e;
        }
    }

    private InventoryItem createNewInventoryItem(UUID productId, UUID storeId) {
        log.debug("Creating new inventory item for product {} at store {}", productId, storeId);

        return InventoryItem.builder()
                .productId(productId)
                .storeId(storeId)
                .onHand(0)
                .available(0)
                .reserved(0)
                .committed(0)
                .inTransit(0)
                .version(0L)
                .syncStatus(SyncStatus.SYNCED)
                .lastSyncAt(Instant.now())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public InventoryItem adjustStockFallback(UUID storeId, UUID productId, int qty,
                                             String actor, String referenceId, Exception ex) {
        ValidateDomainException.validate(ex);
        log.error("Inventory adjust stock fallback triggered for product {} at store {}: {}",
                productId, storeId, ex.getMessage());

        try {
            return this.inventoryRepositoryPort
                    .findByProductIdAndStoreId(productId, storeId)
                    .orElseGet(() -> createNewInventoryItem(productId, storeId));
        } catch (Exception e) {
            log.error("Fallback also failed, returning default inventory item");
            return createNewInventoryItem(productId, storeId);
        }
    }

    public InventoryItem restockFallback(UUID storeId, UUID productId, int qty,
                                         String actor, String referenceId, Exception ex) {
        ValidateDomainException.validate(ex);
        log.error("Inventory restock fallback triggered for product {} at store {}: {}",
                productId, storeId, ex.getMessage());

        try {
            return this.inventoryRepositoryPort
                    .findByProductIdAndStoreId(productId, storeId)
                    .orElseGet(() -> createNewInventoryItem(productId, storeId));
        } catch (Exception e) {
            log.error("Fallback also failed, returning default inventory item");
            return createNewInventoryItem(productId, storeId);
        }
    }

    public void eventPublishFallback(Object event, Exception ex) {
        ValidateDomainException.validate(ex);
        log.warn("Event publishing circuit breaker active - event will be lost: {} - Error: {}",
                event.getClass().getSimpleName(), ex.getMessage());
    }
}
