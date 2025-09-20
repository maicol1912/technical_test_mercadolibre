package com.mercadolibre.distributed_inventory.domain.valueobject;

import lombok.Value;

import java.util.List;

@Value
public class PageResponse<T> {
    List<T> content;
    long totalElements;
    int totalPages;
    int page;
    int size;
}