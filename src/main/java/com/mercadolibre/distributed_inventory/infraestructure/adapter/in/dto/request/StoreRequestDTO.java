package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Datos para crear o actualizar una tienda")
public class StoreRequestDTO {

    @Schema(description = "Código único de la tienda",
            example = "ST001",
            required = true)
    @NotBlank(message = "code is required")
    @Size(max = 20, message = "code cannot exceed 20 characters")
    private String code;

    @Schema(description = "Nombre de la tienda",
            example = "Sucursal Medellín",
            required = true)
    @NotBlank(message = "name is required")
    private String name;

    @Schema(description = "Dirección física de la tienda",
            example = "Cra. 45 #10-25, Medellín, Colombia",
            required = true)
    @NotBlank(message = "address is required")
    private String address;
}

