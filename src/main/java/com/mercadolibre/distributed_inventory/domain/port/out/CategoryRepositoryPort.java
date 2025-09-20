package com.mercadolibre.distributed_inventory.domain.port.out;

import com.mercadolibre.distributed_inventory.domain.model.Category;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageResponse;

import java.util.Optional;
import java.util.UUID;

public interface CategoryRepositoryPort {
    PageResponse<Category> findAll(PageRequest pageRequest);
    Optional<Category> findById(UUID id);
    Category save(Category category);
    Category update(UUID id, Category category);
    void delete(UUID id);
    Optional<Category> findByName(String name);
}
