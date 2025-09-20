package com.mercadolibre.distributed_inventory.domain.port.out;

import com.mercadolibre.distributed_inventory.domain.model.Product;
import com.mercadolibre.distributed_inventory.domain.model.Store;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageResponse;

import java.util.Optional;
import java.util.UUID;

public interface StoreRepositoryPort {
    PageResponse<Store> findAll(PageRequest pageRequest);
    Optional<Store> findById(UUID id);
    Store save(Store store);
    Store update(UUID id, Store store);
    void delete(UUID id);
    Optional<Store> findByCode(String name);
}
