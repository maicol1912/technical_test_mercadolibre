package com.mercadolibre.distributed_inventory.application.service;

import com.mercadolibre.distributed_inventory.domain.exception.AlreadyExistsException;
import com.mercadolibre.distributed_inventory.domain.exception.NotFoundException;
import com.mercadolibre.distributed_inventory.domain.model.Category;
import com.mercadolibre.distributed_inventory.domain.port.in.CategoryUseCase;
import com.mercadolibre.distributed_inventory.domain.port.out.CategoryRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageResponse;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@AllArgsConstructor
public class CategoryService implements CategoryUseCase {

    private final CategoryRepositoryPort categoryRepositoryPort;

    @Transactional
    @Override
    public Category createCategory(Category category) {
        if(categoryRepositoryPort.findByName(category.getName()).isPresent()){
            throw new AlreadyExistsException("category",category.getName());
        }

        Category savedCategory = categoryRepositoryPort.save(category);
        log.info("Category created successfully with id: {}", savedCategory.getId());
        return savedCategory;
    }

    @Override
    public PageResponse<Category> listCategories(PageRequest pageRequest) {
        log.debug("Listing categories with page: {}, size: {}", pageRequest.getPage(), pageRequest.getSize());

        PageResponse<Category> categories = categoryRepositoryPort.findAll(pageRequest);
        log.debug("Found {} categories", categories.getTotalElements());

        return categories;
    }

    @Override
    public Category getCategory(UUID id) {
        log.debug("Getting category with id: {}", id);

        return categoryRepositoryPort.findById(id)
                .orElseThrow(() -> new NotFoundException("category",id.toString()));
    }

    @Override
    @Transactional
    public Category updateCategory(UUID id, Category updated) {
        log.debug("Updating category with id: {}", id);

        if (categoryRepositoryPort.findById(id).isEmpty()) {
            throw new NotFoundException("category",id.toString());
        }

        categoryRepositoryPort.findById(id)
                .filter(existing -> !existing.getName().equals(updated.getName()))
                .ifPresent(existing -> {
                    if (categoryRepositoryPort.findByName(updated.getName()).isEmpty()) {
                        throw new AlreadyExistsException("category",updated.getName());
                    }
                });

        Category updatedCategory = categoryRepositoryPort.update(id, updated);
        log.info("Category updated successfully with id: {}", id);

        return updatedCategory;
    }

    @Override
    @Transactional
    public void deleteCategory(UUID id) {
        log.debug("Deleting category with id: {}", id);

        if (categoryRepositoryPort.findById(id).isEmpty()) {
            throw new NotFoundException("category",id.toString());
        }

        categoryRepositoryPort.delete(id);
        log.info("Category deleted successfully with id: {}", id);
    }
}
