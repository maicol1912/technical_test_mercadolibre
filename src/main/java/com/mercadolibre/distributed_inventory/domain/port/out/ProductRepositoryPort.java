package com.mercadolibre.distributed_inventory.domain.port.out;

import com.mercadolibre.distributed_inventory.domain.model.Product;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageResponse;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepositoryPort {
    PageResponse<Product> findAll(PageRequest pageRequest);
    Optional<Product> findById(UUID id);
    Product save(Product product,UUID categoryId);
    Product update(UUID id, Product product);
    void delete(UUID id);
    Optional<Product> findByName(String name);
    Optional<Product> findBySku(String name);
}
