package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Schema(description = "Información completa de transferencia")
public class TransferResponseDTO {

    @Schema(description = "ID único de la transferencia", example = "123e4567-e89b-12d3-a456-426614174003")
    private UUID id;

    @Schema(description = "Información de la tienda origen")
    private StoreResponseDTO fromStore;

    @Schema(description = "Información de la tienda destino")
    private StoreResponseDTO toStore;

    @Schema(description = "Información del producto transferido")
    private ProductResponseDTO product;

    @Schema(description = "Cantidad transferida", example = "10")
    private Integer quantity;

    @Schema(description = "Estado actual de la transferencia",
            example = "PENDING", allowableValues = {"PENDING", "IN_TRANSIT", "COMPLETED", "FAILED"})
    private String status;

    @Schema(description = "Usuario que solicitó la transferencia", example = "manager1")
    private String requestedBy;

    @Schema(description = "Usuario que aprobó la transferencia", example = "admin")
    private String approvedBy;

    @Schema(description = "Fecha de solicitud", example = "2024-01-15T10:30:00")
    private LocalDateTime requestedAt;

    @Schema(description = "Fecha de inicio", example = "2024-01-15T11:00:00")
    private LocalDateTime startedAt;

    @Schema(description = "Fecha de finalización", example = "2024-01-15T12:30:00")
    private LocalDateTime completedAt;
}
