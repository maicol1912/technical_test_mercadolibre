
package com.mercadolibre.distributed_inventory.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItem {
    private UUID id;
    private UUID productId;
    private UUID storeId;

    private Integer onHand;
    private Integer available;
    private Integer reserved;
    private Integer committed;
    private Integer inTransit;

    private Long version;
    private SyncStatus syncStatus;
    private Instant lastSyncAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String lastUpdatedBy;

    public boolean isConsistent() {
        return onHand.equals(available + reserved + committed);
    }

    public boolean canReserve(Integer quantity) {
        return available != null && quantity != null && available >= quantity;
    }

    public void reserveStock(Integer quantity) {
        if (!canReserve(quantity)) {
            throw new IllegalStateException("Insufficient available stock to reserve: " + quantity);
        }
        this.available -= quantity;
        this.reserved += quantity;
        this.updatedAt = LocalDateTime.now();
        this.version++;
    }


    public void releaseStock(Integer quantity) {
        if (this.reserved < quantity) {
            throw new IllegalStateException("Insufficient reserved stock to release: " + quantity);
        }
        this.reserved -= quantity;
        this.available += quantity;
        this.updatedAt = LocalDateTime.now();
        this.version++;
    }

    public void confirmSale(Integer quantity) {
        if (this.reserved < quantity) {
            throw new IllegalStateException("Insufficient reserved stock to confirm sale: " + quantity);
        }
        this.reserved -= quantity;
        this.committed += quantity;
        this.onHand -= quantity;
        this.updatedAt = LocalDateTime.now();
        this.version++;
    }

    public void completeDelivery(Integer quantity) {
        if (this.committed < quantity) {
            throw new IllegalStateException("Insufficient committed stock to complete delivery: " + quantity);
        }
        this.committed -= quantity;
        this.updatedAt = LocalDateTime.now();
        this.version++;
    }

    public void addStock(Integer quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to add must be positive");
        }
        this.onHand += quantity;
        this.available += quantity;
        this.updatedAt = LocalDateTime.now();
        this.version++;
    }

    public void adjustStock(Integer adjustment, String actor, String referenceId) {
        int newOnHand = this.onHand + adjustment;
        if (newOnHand < 0) {
            throw new IllegalStateException("Stock cannot be negative after adjustment. Current: " +
                    this.onHand + ", Adjustment: " + adjustment + ", Result would be: " + newOnHand);
        }

        if (adjustment < 0) {
            int absoluteAdjustment = Math.abs(adjustment);
            if (this.available < absoluteAdjustment) {
                throw new IllegalStateException("Cannot adjust - insufficient available stock. Available: " +
                        this.available + ", Trying to reduce: " + absoluteAdjustment);
            }
        }

        this.onHand += adjustment;
        this.available += adjustment;

        this.lastUpdatedBy = actor;
        this.updatedAt = LocalDateTime.now();
        this.version++;
    }


    public void markInTransit(Integer quantity) {
        if (!canReserve(quantity)) {
            throw new IllegalStateException("Insufficient available stock for transfer");
        }
        this.available -= quantity;
        this.inTransit += quantity;
        this.updatedAt = LocalDateTime.now();
        this.version++;
    }

    public void receiveTransfer(Integer quantity) {
        this.onHand += quantity;
        this.available += quantity;
        this.updatedAt = LocalDateTime.now();
        this.version++;
    }

    public void confirmTransferOut(Integer quantity) {
        if (this.inTransit < quantity) {
            throw new IllegalStateException("Insufficient in-transit stock");
        }
        this.inTransit -= quantity;
        this.onHand -= quantity;
        this.updatedAt = LocalDateTime.now();
        this.version++;
    }

    public static InventoryItem empty(UUID productId, UUID storeId) {
        return InventoryItem.builder()
                .id(UUID.randomUUID())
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

    @Override
    public String toString() {
        return String.format("InventoryItem{product=%s, store=%s, onHand=%d, available=%d, reserved=%d, committed=%d, consistent=%s}",
                productId, storeId, onHand, available, reserved, committed, isConsistent());
    }
}