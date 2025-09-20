package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.UUID;

@Data
@Schema(description = "Datos para confirmar la venta de un producto")
public class ConfirmSaleRequestDTO {

    @Schema(description = "ID de la tienda donde se realiza la venta",
            example = "123e4567-e89b-12d3-a456-426614174001", required = true)
    @NotNull(message = "Store ID is required")
    private UUID storeId;

    @Schema(description = "ID del producto vendido",
            example = "123e4567-e89b-12d3-a456-426614174000", required = true)
    @NotNull(message = "Product ID is required")
    private UUID productId;

    @Schema(description = "Cantidad de unidades vendidas",
            example = "5", required = true)
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be greater than 0")
    private Integer quantity;

    @Schema(description = "Referencia de la orden asociada a la venta",
            example = "ORDER-2025-001", required = true)
    @NotBlank(message = "Order reference is required")
    private String orderRef;
}
