package com.mercadolibre.distributed_inventory.domain.exception;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class InvalidReservationException extends DomainException {
    public InvalidReservationException(String message, UUID productId, UUID storeId, Integer quantity) {
        super(String.format("%s - Product: %s, Store: %s, Quantity: %d",
                message, productId, storeId, quantity), HttpStatus.CONFLICT,"INVALID_RESERVATION");
    }
}