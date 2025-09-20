package com.mercadolibre.distributed_inventory.domain.exception;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class InsufficientStockException extends DomainException {
    private final UUID productId;
    private final UUID storeId;
    private final Integer requested;
    private final Integer available;

    public InsufficientStockException(UUID productId, UUID storeId, Integer requested, Integer available) {
        super(String.format("Insufficient stock for product %s at store %s. Requested: %d, Available: %d",
                productId, storeId, requested, available), HttpStatus.CONFLICT,"INSUFFICIENT_STOCK");
        this.productId = productId;
        this.storeId = storeId;
        this.requested = requested;
        this.available = available;
    }

    public UUID getProductId() { return productId; }
    public UUID getStoreId() { return storeId; }
    public Integer getRequested() { return requested; }
    public Integer getAvailable() { return available; }
}