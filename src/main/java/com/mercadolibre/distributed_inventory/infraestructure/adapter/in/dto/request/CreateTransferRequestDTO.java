package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.UUID;

@Data
@Schema(description = "Datos para crear transferencia entre tiendas")
public class CreateTransferRequestDTO {

    @Schema(description = "ID de la tienda origen",
            example = "123e4567-e89b-12d3-a456-426614174001", required = true)
    @NotNull(message = "From store ID is required")
    private UUID fromStoreId;

    @Schema(description = "ID de la tienda destino",
            example = "123e4567-e89b-12d3-a456-426614174002", required = true)
    @NotNull(message = "To store ID is required")
    private UUID toStoreId;

    @Schema(description = "ID del producto a transferir",
            example = "123e4567-e89b-12d3-a456-426614174000", required = true)
    @NotNull(message = "Product ID is required")
    private UUID productId;

    @Schema(description = "Cantidad a transferir", example = "10", required = true)
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be greater than 0")
    private Integer quantity;

    @Schema(description = "Usuario que solicita la transferencia", example = "manager1", required = true)
    @NotBlank(message = "Requested by is required")
    @Size(max = 100, message = "Requested by cannot exceed 100 characters")
    private String requestedBy;
}
