package com.mercadolibre.distributed_inventory.domain.exception;

import org.springframework.http.HttpStatus;

public class TokenExpiredException extends DomainException {
    public TokenExpiredException(String message) {
        super("TOKEN_EXPIRED", HttpStatus.UNAUTHORIZED,message);
    }
}
