package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
@Schema(description = "Información de la tienda")
public class StoreResponseDTO {

    @Schema(description = "ID único de la tienda", example = "123e4567-e89b-12d3-a456-426614174001")
    private UUID id;

    @Schema(description = "Código de la tienda", example = "STORE-001")
    private String code;

    @Schema(description = "Nombre de la tienda", example = "Sucursal Medellín")
    private String name;

    @Schema(description = "Dirección física de la tienda", example = "Cra. 43 #10-25, Medellín")
    private String address;
}