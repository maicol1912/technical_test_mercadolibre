package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Detalle completo del inventario de un producto en una tienda")
public class InventoryResponseDTO {

    @Schema(description = "ID único del inventario", example = "123e4567-e89b-12d3-a456-426614174020")
    private UUID id;

    @Schema(description = "ID del producto", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID productId;

    @Schema(description = "ID de la tienda", example = "123e4567-e89b-12d3-a456-426614174001")
    private UUID storeId;

    @Schema(description = "Stock físico total en tienda", example = "120")
    private Integer onHand;

    @Schema(description = "Stock disponible para venta", example = "100")
    private Integer available;

    @Schema(description = "Stock reservado temporalmente", example = "15")
    private Integer reserved;

    @Schema(description = "Stock comprometido (vendido no entregado)", example = "5")
    private Integer committed;

    @Schema(description = "Stock en transferencia hacia/desde la tienda", example = "0")
    private Integer inTransit;

    @Schema(description = "Estado de sincronización", example = "SYNCED")
    private String syncStatus;

    @Schema(description = "Última sincronización con sistemas externos", example = "2024-01-15T12:00:00Z")
    private Instant lastSyncAt;

    @Schema(description = "Última actualización en el sistema", example = "2024-01-15T12:05:00")
    private LocalDateTime lastUpdated;
}