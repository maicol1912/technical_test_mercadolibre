package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.UUID;

@Data
@Schema(description = "Datos para reabastecer stock en una tienda")
public class RestockRequestDTO {

    @Schema(description = "ID de la tienda a reabastecer",
            example = "123e4567-e89b-12d3-a456-426614174001",
            required = true)
    @NotNull(message = "Store ID is required")
    private UUID storeId;

    @Schema(description = "ID del producto a reabastecer",
            example = "123e4567-e89b-12d3-a456-426614174000",
            required = true)
    @NotNull(message = "Product ID is required")
    private UUID productId;

    @Schema(description = "Cantidad a añadir al stock",
            example = "100",
            required = true)
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be greater than 0")
    private Integer quantity;

    @Schema(description = "Usuario que realiza el reabastecimiento",
            example = "system",
            required = true)
    @NotBlank(message = "Actor is required")
    @Size(max = 100, message = "Actor cannot exceed 100 characters")
    private String actor;

    @Schema(description = "Referencia externa del reabastecimiento",
            example = "RESTOCK-2024-001")
    @Size(max = 255, message = "Reference ID cannot exceed 255 characters")
    private String referenceId;
}
