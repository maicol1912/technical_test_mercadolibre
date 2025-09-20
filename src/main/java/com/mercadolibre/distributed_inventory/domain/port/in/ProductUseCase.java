package com.mercadolibre.distributed_inventory.domain.port.in;

import com.mercadolibre.distributed_inventory.domain.model.Category;
import com.mercadolibre.distributed_inventory.domain.model.Product;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageResponse;

import java.util.List;
import java.util.UUID;

public interface ProductUseCase {
    Product createProduct(Product product, UUID categoryId);
    PageResponse<Product> listProducts(PageRequest pageRequest);
    Product getProduct(UUID id);
    Product updateProduct(UUID id, Product updated);
    void deleteProduct(UUID id);
}
