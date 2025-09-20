package com.mercadolibre.distributed_inventory.domain.exception;

import org.springframework.http.HttpStatus;

public class AccessDeniedException extends DomainException {
    public AccessDeniedException(String message) {
        super("ACCESS_DENIED", HttpStatus.FORBIDDEN,message);
    }
}
