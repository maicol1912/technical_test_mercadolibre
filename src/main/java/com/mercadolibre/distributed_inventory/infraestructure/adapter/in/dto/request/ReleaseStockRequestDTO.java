package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.UUID;

@Data
@Schema(description = "Datos para liberar stock previamente reservado")
public class ReleaseStockRequestDTO {

    @Schema(description = "ID de la tienda donde liberar stock",
            example = "123e4567-e89b-12d3-a456-426614174001",
            required = true)
    @NotNull(message = "Store ID is required")
    private UUID storeId;

    @Schema(description = "ID del producto a liberar",
            example = "123e4567-e89b-12d3-a456-426614174000",
            required = true)
    @NotNull(message = "Product ID is required")
    private UUID productId;

    @Schema(description = "Cantidad a liberar",
            example = "5",
            required = true)
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be greater than 0")
    private Integer quantity;

    @Schema(description = "Referencia de la orden que liberó stock",
            example = "ORDER-2024-001",
            required = true)
    @NotBlank(message = "Order reference is required")
    private String orderRef;
}
