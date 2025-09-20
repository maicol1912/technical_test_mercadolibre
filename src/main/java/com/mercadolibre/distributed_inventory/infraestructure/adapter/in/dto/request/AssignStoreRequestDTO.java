package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
@Schema(description = "Datos para asignar un usuario a una tienda específica")
public class AssignStoreRequestDTO {

    @Schema(description = "ID de la tienda a asignar",
            example = "123e4567-e89b-12d3-a456-426614174001",
            required = true)
    @NotNull(message = "Store ID is required")
    private UUID storeId;
}