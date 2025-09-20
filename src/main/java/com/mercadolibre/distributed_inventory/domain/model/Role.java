package com.mercadolibre.distributed_inventory.domain.model;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class Role {
    private UUID id;
    private RoleName name;
    private String description;

    public enum RoleName {
        ADMIN,
        EMPLOYEE
    }
}

