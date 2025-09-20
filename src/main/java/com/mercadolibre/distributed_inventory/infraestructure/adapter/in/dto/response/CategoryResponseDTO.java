package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@Schema(description = "Categoría de productos")
public class CategoryResponseDTO {

    @Schema(description = "ID de la categoría", example = "123e4567-e89b-12d3-a456-426614174010")
    private UUID id;

    @Schema(description = "Nombre de la categoría", example = "Electrónica")
    private String name;

    @Schema(description = "Descripción de la categoría", example = "Dispositivos electrónicos y accesorios")
    private String description;

    @Schema(description = "Fecha de creación", example = "2024-01-15T10:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Fecha de última actualización", example = "2024-01-20T18:45:00")
    private LocalDateTime updatedAt;
}