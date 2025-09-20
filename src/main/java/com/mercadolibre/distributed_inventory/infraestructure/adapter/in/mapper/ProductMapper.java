package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper;

import com.mercadolibre.distributed_inventory.domain.model.Category;
import com.mercadolibre.distributed_inventory.domain.model.Product;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.ProductRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.ProductResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.ProductEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.CategoryEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class ProductMapper {

    private final CategoryMapper categoryMapper;

    public Product entityToDomain(ProductEntity entity) {
        return Product.builder()
                .id(entity.getId())
                .sku(entity.getSku())
                .name(entity.getName())
                .description(entity.getDescription())
                .category(categoryMapper.entityToDomain(entity.getCategory()))
                .price(entity.getPrice())
                .build();
    }

    public ProductEntity domainToEntity(Product domain,CategoryEntity category) {
        return ProductEntity.builder()
                .sku(domain.getSku())
                .name(domain.getName())
                .category(category)
                .description(domain.getDescription())
                .price(domain.getPrice())
                .build();
    }
    public Product dtoToDomain(ProductRequestDTO dto) {
        return Product.builder()
                .sku(dto.getSku())
                .name(dto.getName())
                .description(dto.getDescription())
                .category(Category.builder().id(dto.getCategoryId()).build())
                .price(dto.getPrice())
                .build();
    }

    public ProductResponseDTO domainToResponse(Product product) {
        return ProductResponseDTO.builder()
                .id(product.getId())
                .sku(product.getSku())
                .name(product.getName())
                .description(product.getDescription())
                .category(categoryMapper.domainToResponse(product.getCategory()))
                .price(product.getPrice())
                .build();
    }
}

