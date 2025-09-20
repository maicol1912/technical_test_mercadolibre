package com.mercadolibre.distributed_inventory.domain.model;

import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.InventoryItemEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockAvailability {
    private UUID productId;
    private UUID storeId;
    private Integer available;
    private Integer reserved;
    private Integer total;
    private Integer committed;
    private Integer inTransit;
    private SyncStatus syncStatus;
    private Instant lastUpdated;

    public boolean isAvailable(Integer requestedQuantity) {
        if (requestedQuantity == null || requestedQuantity <= 0) {
            return false;
        }
        return available != null && available >= requestedQuantity;
    }

    public double getAvailabilityRatio() {
        if (total == null || total == 0) {
            return 0.0;
        }
        return available != null ? (double) available / total : 0.0;
    }

    public boolean isLowStock(Integer threshold) {
        if (threshold == null || threshold < 0) {
            return false;
        }
        return available != null && available <= threshold;
    }

    public boolean isOutOfStock() {
        return available == null || available == 0;
    }

    @Override
    public String toString() {
        return String.format("StockAvailability{product=%s, store=%s, available=%d, total=%d, ratio=%.2f, status=%s}",
                productId, storeId, available, total, getAvailabilityRatio(), syncStatus);
    }
}