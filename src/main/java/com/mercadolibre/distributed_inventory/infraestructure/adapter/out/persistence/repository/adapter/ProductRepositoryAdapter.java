package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.adapter;

import com.mercadolibre.distributed_inventory.domain.exception.NotFoundException;
import com.mercadolibre.distributed_inventory.domain.model.Category;
import com.mercadolibre.distributed_inventory.domain.model.Product;
import com.mercadolibre.distributed_inventory.domain.port.out.CategoryRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.ProductRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageResponse;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.CategoryMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.ProductMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.CategoryEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.ProductEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.CategoryRepository;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductRepositoryAdapter implements ProductRepositoryPort {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Override
    public PageResponse<Product> findAll(PageRequest pageRequest) {
        Pageable pageable = org.springframework.data.domain.PageRequest.of(
                pageRequest.getPage(),
                pageRequest.getSize()
        );

        Page<ProductEntity> categoryPage = this.productRepository.findAll(pageable);

        List<Product> products = categoryPage.getContent()
                .stream()
                .map(this.productMapper::entityToDomain)
                .toList();

        return new PageResponse<Product>(
                products,
            categoryPage.getTotalElements(),
            categoryPage.getTotalPages(),
            categoryPage.getNumber(),
            categoryPage.getSize()
        );
    }

    @Override
    public Optional<Product> findById(UUID id) {
        Optional<ProductEntity> product = this.productRepository.findById(id);

        return product.map(this.productMapper::entityToDomain);
    }

    @Override
    public Product save(Product product, UUID categoryId) {
        CategoryEntity categoryEntity = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Category", categoryId.toString()));

        ProductEntity productEntity = productMapper.domainToEntity(product, categoryEntity);

        ProductEntity savedEntity = productRepository.save(productEntity);

        return productMapper.entityToDomain(savedEntity);
    }

    @Override
    public Product update(UUID id, Product product) {
        ProductEntity existingEntity = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("product",id.toString()));

        Optional<CategoryEntity> category = categoryRepository.findById(product.getCategory().getId());
        if(category.isEmpty()){
            throw new NotFoundException("category",product.getCategory().getId().toString());
        }

        existingEntity.setName(product.getName());
        existingEntity.setDescription(product.getDescription());
        existingEntity.setSku(product.getSku());
        existingEntity.setCategory(category.get());
        existingEntity.setPrice(product.getPrice());
        return this.productMapper.entityToDomain(
                this.productRepository.save(existingEntity)
        );
    }

    @Override
    public void delete(UUID id) {
        this.productRepository.deleteById(id);
    }

    @Override
    public Optional<Product> findByName(String name) {
        Optional<ProductEntity> product = this.productRepository.findByName(name);
        return product.map(this.productMapper::entityToDomain);
    }

    @Override
    public Optional<Product> findBySku(String name) {
        Optional<ProductEntity> product = this.productRepository.findBySku(name);
        return product.map(this.productMapper::entityToDomain);
    }
}
