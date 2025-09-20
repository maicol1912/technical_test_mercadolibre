package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper;

import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageResponse;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.PageRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.PageResponseDTO;

import java.util.function.Function;
import java.util.stream.Collectors;

public class PageMapper {

    public static PageRequest toDomain(PageRequestDTO dto) {
        if (dto == null) {
            return new PageRequest(0, 10);
        }
        return new PageRequest(dto.getPage(), dto.getSize());
    }

    public static <T, R> PageResponseDTO<R> toDto(PageResponse<T> domainPage, Function<T, R> mapper) {
        PageResponseDTO<R> dto = new PageResponseDTO<>();
        dto.setContent(domainPage.getContent()
                .stream()
                .map(mapper)
                .collect(Collectors.toList()));
        dto.setTotalElements(domainPage.getTotalElements());
        dto.setTotalPages(domainPage.getTotalPages());
        dto.setPage(domainPage.getPage());
        dto.setSize(domainPage.getSize());
        return dto;
    }
}
