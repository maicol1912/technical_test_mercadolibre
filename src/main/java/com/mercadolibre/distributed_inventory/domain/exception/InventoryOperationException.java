package com.mercadolibre.distributed_inventory.domain.exception;

import org.springframework.http.HttpStatus;

public class InventoryOperationException extends DomainException {

    public InventoryOperationException(String message) {
        super(message,
                HttpStatus.UNPROCESSABLE_ENTITY,
                "INVENTORY_OPERATION_FAILED");
    }

    public InventoryOperationException(String message, Throwable cause) {
        super(message, cause,
                HttpStatus.UNPROCESSABLE_ENTITY,
                "INVENTORY_OPERATION_FAILED");
    }
}