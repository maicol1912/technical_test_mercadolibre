package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Información de disponibilidad de stock")
public class StockAvailabilityResponseDTO {

    @Schema(description = "ID del producto", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID productId;

    @Schema(description = "ID de la tienda", example = "123e4567-e89b-12d3-a456-426614174001")
    private UUID storeId;

    @Schema(description = "Stock disponible para venta", example = "85")
    private Integer available;

    @Schema(description = "Stock reservado temporalmente", example = "15")
    private Integer reserved;

    @Schema(description = "Stock total en tienda", example = "120")
    private Integer total;

    @Schema(description = "Stock comprometido (vendido no entregado)", example = "20")
    private Integer committed;

    @Schema(description = "Stock en transferencia", example = "0")
    private Integer inTransit;

    @Schema(description = "Estado de sincronización", example = "SYNCED")
    private String syncStatus;

    @Schema(description = "Última actualización", example = "2024-01-15T10:30:00Z")
    private Instant lastUpdated;

    @Schema(description = "Indica si tiene stock bajo", example = "false")
    private Boolean isLowStock;

    @Schema(description = "Indica si está sin stock", example = "false")
    private Boolean isOutOfStock;

    @Schema(description = "Ratio de disponibilidad (disponible/total)", example = "0.7083")
    private Double availabilityRatio;
}