package com.mercadolibre.distributed_inventory.domain.exception;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class InventoryInconsistencyException extends DomainException {
    public InventoryInconsistencyException(String message, UUID productId, UUID storeId) {
        super(String.format("%s - Product: %s, Store: %s", message, productId, storeId), HttpStatus.CONFLICT,"INVENTORY_INCONSISTENCY");
    }
}
