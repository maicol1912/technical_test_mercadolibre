package com.mercadolibre.distributed_inventory.application.service;

import com.mercadolibre.distributed_inventory.domain.exception.AlreadyExistsException;
import com.mercadolibre.distributed_inventory.domain.exception.NotFoundException;
import com.mercadolibre.distributed_inventory.domain.model.Category;
import com.mercadolibre.distributed_inventory.domain.model.Product;
import com.mercadolibre.distributed_inventory.domain.port.in.ProductUseCase;
import com.mercadolibre.distributed_inventory.domain.port.out.CategoryRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.ProductRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageResponse;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;


@Service
@AllArgsConstructor
@Slf4j
public class ProductService implements ProductUseCase {

    private final ProductRepositoryPort productRepositoryPort;
    private final CategoryRepositoryPort categoryRepositoryPort;

    @Transactional
    @Override
    public Product createProduct(Product product,UUID categoryId) {
        if(productRepositoryPort.findByName(product.getName()).isPresent()){
            throw new AlreadyExistsException("product",product.getName());
        }
        Optional<Category> category = categoryRepositoryPort.findById(categoryId);

        if(category.isEmpty()){
            throw new NotFoundException("category",categoryId.toString());
        }

        Product productSaved = productRepositoryPort.save(product,categoryId);
        log.info("product created successfully with id: {}", productSaved.getId());
        return productSaved;
    }

    @Override
    public PageResponse<Product> listProducts(PageRequest pageRequest) {
        log.debug("Listing products with page: {}, size: {}", pageRequest.getPage(), pageRequest.getSize());

        PageResponse<Product> categories = productRepositoryPort.findAll(pageRequest);
        log.debug("Found {} products", categories.getTotalElements());

        return categories;
    }

    @Override
    public Product getProduct(UUID id) {
        log.debug("Getting category with id: {}", id);

        return productRepositoryPort.findById(id)
                .orElseThrow(() -> new NotFoundException("product",id.toString()));
    }

    @Override
    @Transactional
    public Product updateProduct(UUID id, Product updated) {
        log.debug("Updating product with id: {}", id);

        if (categoryRepositoryPort.findById(id).isEmpty()) {
            throw new NotFoundException("product",id.toString());
        }

        productRepositoryPort.findById(id)
                .ifPresent(existing -> {
                    boolean nameChanged = !existing.getName().equals(updated.getName());
                    boolean skuChanged = !existing.getSku().equals(updated.getSku());
                    boolean categoryChanged = !existing.getCategory().getId().equals(updated.getCategory().getId());

                    if (nameChanged || skuChanged || categoryChanged) {
                        productRepositoryPort.findBySku(updated.getSku())
                                .filter(p -> !p.getId().equals(id))
                                .ifPresent(p -> {
                                    throw new AlreadyExistsException("Product", "SKU already in use");
                                });
                    }
                });

        Product productUpdated = productRepositoryPort.update(id, updated);
        log.info("Product updated successfully with id: {}", id);

        return productUpdated;
    }

    @Override
    @Transactional
    public void deleteProduct(UUID id) {
        log.debug("Deleting product with id: {}", id);
        if (productRepositoryPort.findById(id).isEmpty()) {
            throw new NotFoundException("product", id.toString());
        }

        categoryRepositoryPort.delete(id);
        log.info("product deleted successfully with id: {}", id);
    }
}
