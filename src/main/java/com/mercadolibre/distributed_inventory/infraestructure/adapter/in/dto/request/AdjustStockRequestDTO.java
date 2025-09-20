package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.UUID;

@Data
@Schema(description = "Datos para ajustar stock de productos")
public class AdjustStockRequestDTO {

    @Schema(description = "ID de la tienda donde ajustar stock",
            example = "123e4567-e89b-12d3-a456-426614174001", required = true)
    @NotNull(message = "Store ID is required")
    private UUID storeId;

    @Schema(description = "ID del producto a ajustar",
            example = "123e4567-e89b-12d3-a456-426614174000", required = true)
    @NotNull(message = "Product ID is required")
    private UUID productId;

    @Schema(description = "Cantidad a ajustar (positivo suma, negativo resta)",
            example = "50", required = true)
    @NotNull(message = "Quantity is required")
    private Integer quantity;

    @Schema(description = "Usuario que realiza el ajuste", example = "admin", required = true)
    @NotBlank(message = "Actor is required")
    @Size(max = 100, message = "Actor cannot exceed 100 characters")
    private String actor;

    @Schema(description = "Referencia externa del ajuste", example = "ADJ-2024-001")
    @Size(max = 255, message = "Reference ID cannot exceed 255 characters")
    private String referenceId;
}
