package com.mercadolibre.distributed_inventory.domain.model;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class Store {
    private UUID id;
    private String code;
    private String name;
    private String address;
}
