package com.mercadolibre.distributed_inventory.domain.exception;

import org.springframework.http.HttpStatus;

public class AlreadyExistsException extends DomainException {

    public AlreadyExistsException(String resource, String parameter) {
        super(String.format("%s already exists with: %s", resource, parameter),
                HttpStatus.CONFLICT,
                "RESOURCE_ALREADY_EXISTS");
    }

    public AlreadyExistsException(String resource, String parameter, String value) {
        super(String.format("%s already exists with %s: %s", resource, parameter, value),
                HttpStatus.CONFLICT,
                "RESOURCE_ALREADY_EXISTS");
    }
}