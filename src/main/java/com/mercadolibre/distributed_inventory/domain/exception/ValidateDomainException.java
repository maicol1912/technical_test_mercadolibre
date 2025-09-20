package com.mercadolibre.distributed_inventory.domain.exception;

public class ValidateDomainException {
    public static void validate(Exception ex) {
        if (ex instanceof InsufficientStockException ||
                ex instanceof InvalidReservationException ||
                ex instanceof NotFoundException ||
                ex instanceof IllegalArgumentException) {
            throw (RuntimeException) ex;
        }
    }
}
