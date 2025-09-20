package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
@Schema(description = "Información del producto")
public class ProductResponseDTO {

    @Schema(description = "ID único del producto", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "Código SKU del producto", example = "SKU-12345")
    private String sku;

    @Schema(description = "Nombre del producto", example = "iPhone 15 Pro")
    private String name;

    @Schema(description = "Descripción del producto", example = "Smartphone Apple con 256GB de almacenamiento")
    private String description;

    @Schema(description = "Categoría del producto")
    private CategoryResponseDTO category;

    @Schema(description = "Precio del producto", example = "1200.50")
    private Double price;
}

