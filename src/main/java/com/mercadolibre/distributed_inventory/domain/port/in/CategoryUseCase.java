package com.mercadolibre.distributed_inventory.domain.port.in;

import com.mercadolibre.distributed_inventory.domain.model.Category;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageResponse;

import java.util.UUID;

public interface CategoryUseCase {
    Category createCategory(Category category);
    PageResponse<Category> listCategories(PageRequest pageRequest);
    Category getCategory(UUID id);
    Category updateCategory(UUID id, Category updated);
    void deleteCategory(UUID id);
}
