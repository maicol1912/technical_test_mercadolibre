package com.mercadolibre.distributed_inventory.domain.valueobject;

import lombok.Value;

@Value
public class PageRequest {
    int page;
    int size;
}