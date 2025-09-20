package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.UUID;

@Data
@Schema(description = "Datos para crear o actualizar un producto")
public class ProductRequestDTO {

    @Schema(description = "Código SKU del producto",
            example = "SKU-12345",
            required = true)
    @NotBlank(message = "SKU must not be empty")
    private String sku;

    @Schema(description = "Nombre del producto",
            example = "Smartphone Samsung Galaxy S23",
            required = true)
    @NotBlank(message = "Name must not be empty")
    private String name;

    @Schema(description = "Descripción del producto",
            example = "Celular gama alta con 256GB de almacenamiento",
            required = true)
    @NotBlank(message = "Description must not be empty")
    private String description;

    @Schema(description = "ID de la categoría del producto",
            example = "123e4567-e89b-12d3-a456-426614174001",
            required = true)
    @NotNull(message = "Category is required")
    private UUID categoryId;

    @Schema(description = "Precio del producto",
            example = "999.99",
            required = true)
    @NotNull(message = "Price is required")
    @Positive(message = "Price must be greater than 0")
    private Double price;
}

