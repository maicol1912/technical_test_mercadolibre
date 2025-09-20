package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@Schema(description = "Respuesta genérica para paginación de resultados")
public class PageResponseDTO<T> {

    @Schema(description = "Contenido de la página")
    private List<T> content;

    @Schema(description = "Número de la página actual", example = "0")
    private int page;

    @Schema(description = "Tamaño de la página", example = "10")
    private int size;

    @Schema(description = "Cantidad total de elementos", example = "250")
    private long totalElements;

    @Schema(description = "Cantidad total de páginas", example = "25")
    private int totalPages;

    @Schema(description = "Indica si es la última página", example = "false")
    private boolean last;

    public PageResponseDTO(List<T> content, int page, int size, long totalElements, int totalPages, boolean last) {
        this.content = content;
        this.page = page;
        this.size = size;
        this.totalElements = totalElements;
        this.totalPages = totalPages;
        this.last = last;
    }
}
