package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Parámetros para realizar una búsqueda paginada")
public class PageRequestDTO {

    @Schema(description = "Número de página (empezando desde 0)",
            example = "0",
            defaultValue = "0")
    private int page = 0;

    @Schema(description = "Cantidad de elementos por página",
            example = "10",
            defaultValue = "10")
    private int size = 10;

    @Schema(description = "Campo por el cual ordenar",
            example = "name",
            defaultValue = "name")
    private String sortBy = "name";

    @Schema(description = "Dirección de ordenamiento",
            allowableValues = {"asc", "desc"},
            example = "asc",
            defaultValue = "asc")
    private String direction = "asc";
}
