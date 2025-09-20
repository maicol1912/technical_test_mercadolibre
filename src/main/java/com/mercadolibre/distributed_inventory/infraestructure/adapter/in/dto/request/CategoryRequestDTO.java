package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Datos para crear o actualizar una categoría de productos")
public class CategoryRequestDTO {

    @Schema(description = "Nombre de la categoría",
            example = "Electrónica",
            required = true)
    @NotBlank(message = "the category name is required")
    @Size(max = 100, message = "The name cannot exceed 100 characters.")
    private String name;

    @Schema(description = "Descripción de la categoría",
            example = "Dispositivos electrónicos como celulares, tablets y laptops")
    @Size(max = 255, message = "The description cannot exceed 255 characters.")
    private String description;
}