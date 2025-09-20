package com.mercadolibre.distributed_inventory.domain.model;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class Product {
    private UUID id;
    private String sku;
    private String name;
    private String description;
    private Category category;
    private Double price;
}
