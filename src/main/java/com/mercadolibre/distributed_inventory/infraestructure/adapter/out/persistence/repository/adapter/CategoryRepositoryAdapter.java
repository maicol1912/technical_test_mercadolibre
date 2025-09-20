package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.adapter;

import com.mercadolibre.distributed_inventory.domain.model.Category;
import com.mercadolibre.distributed_inventory.domain.port.out.CategoryRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageResponse;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.CategoryMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.CategoryEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class CategoryRepositoryAdapter implements CategoryRepositoryPort {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    public PageResponse<Category> findAll(PageRequest pageRequest) {
        Pageable pageable = org.springframework.data.domain.PageRequest.of(
                pageRequest.getPage(),
                pageRequest.getSize()
        );

        Page<CategoryEntity> categoryPage = this.categoryRepository.findAll(pageable);

        List<Category> categories = categoryPage.getContent()
                .stream()
                .map(this.categoryMapper::entityToDomain)
                .toList();

        return new PageResponse<Category>(
            categories,
            categoryPage.getTotalElements(),
            categoryPage.getTotalPages(),
            categoryPage.getNumber(),
            categoryPage.getSize()
        );
    }

    @Override
    public Optional<Category> findById(UUID id) {
        Optional<CategoryEntity> category = this.categoryRepository.findById(id);
        return category.map(this.categoryMapper::entityToDomain);
    }

    @Override
    public Category save(Category category) {
        return this.categoryMapper.entityToDomain(
                this.categoryRepository.save(this.categoryMapper.domainToEntity(category))
        );
    }

    @Override
    public Category update(UUID id, Category category) {
        CategoryEntity existingEntity = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        existingEntity.setName(category.getName());
        existingEntity.setDescription(category.getDescription());

        return this.categoryMapper.entityToDomain(
                this.categoryRepository.save(existingEntity)
        );
    }

    @Override
    public void delete(UUID id) {
        this.categoryRepository.deleteById(id);
    }

    @Override
    public Optional<Category> findByName(String name) {
        Optional<CategoryEntity> category = this.categoryRepository.findByName(name);
        return category.map(this.categoryMapper::entityToDomain);
    }
}
