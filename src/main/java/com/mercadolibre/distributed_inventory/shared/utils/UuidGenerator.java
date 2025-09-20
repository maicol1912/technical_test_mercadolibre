package com.mercadolibre.distributed_inventory.shared.utils;

import java.util.UUID;


@FunctionalInterface
public interface UuidGenerator {
    UUID generate();
}
