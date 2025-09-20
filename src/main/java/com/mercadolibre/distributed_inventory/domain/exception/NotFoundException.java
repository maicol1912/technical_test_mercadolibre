package com.mercadolibre.distributed_inventory.domain.exception;

import org.springframework.http.HttpStatus;

public class NotFoundException extends DomainException {

    public NotFoundException(String resource, String parameter) {
        super(String.format("%s not found with %s", resource, parameter),
                HttpStatus.NOT_FOUND,
                "RESOURCE_NOT_FOUND");
    }

    public NotFoundException(String resource, String parameter, String value) {
        super(String.format("%s not found with %s: %s", resource, parameter, value),
                HttpStatus.NOT_FOUND,
                "RESOURCE_NOT_FOUND");
    }
}