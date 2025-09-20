package com.mercadolibre.distributed_inventory.unit.application.service;

import com.mercadolibre.distributed_inventory.application.service.ProductService;
import com.mercadolibre.distributed_inventory.domain.exception.AlreadyExistsException;
import com.mercadolibre.distributed_inventory.domain.exception.NotFoundException;
import com.mercadolibre.distributed_inventory.domain.model.Category;
import com.mercadolibre.distributed_inventory.domain.model.Product;
import com.mercadolibre.distributed_inventory.domain.port.out.CategoryRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.ProductRepositoryPort;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepositoryPort productRepositoryPort;

    @Mock
    private CategoryRepositoryPort categoryRepositoryPort;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldCreateProductSuccessfully() {
        UUID categoryId = UUID.randomUUID();
        Category category = Category.builder()
                .id(categoryId)
                .name("Electronics")
                .description("Electronic devices")
                .build();

        Product product = Product.builder()
                .sku("TEST-001")
                .name("Test Product")
                .description("Test Description")
                .price(99.99)
                .build();

        Product savedProduct = Product.builder()
                .id(UUID.randomUUID())
                .sku("TEST-001")
                .name("Test Product")
                .description("Test Description")
                .category(category)
                .price(99.99)
                .build();

        Mockito.when(productRepositoryPort.findByName("Test Product")).thenReturn(Optional.empty());
        Mockito.when(categoryRepositoryPort.findById(categoryId)).thenReturn(Optional.of(category));
        Mockito.when(productRepositoryPort.save(product, categoryId)).thenReturn(savedProduct);

        Product result = productService.createProduct(product, categoryId);

        Assertions.assertThat(result.getId()).isNotNull();
        Assertions.assertThat(result.getName()).isEqualTo("Test Product");
        Assertions.assertThat(result.getCategory().getId()).isEqualTo(categoryId);
    }

    @Test
    void shouldThrowExceptionWhenProductNameAlreadyExists() {
        Product product = Product.builder()
                .name("Test Product")
                .build();

        Product existingProduct = Product.builder()
                .id(UUID.randomUUID())
                .name("Test Product")
                .build();

        Mockito.when(productRepositoryPort.findByName("Test Product")).thenReturn(Optional.of(existingProduct));

        Assertions.assertThatThrownBy(() -> productService.createProduct(product, UUID.randomUUID()))
                .isInstanceOf(AlreadyExistsException.class);
    }

    @Test
    void shouldThrowExceptionWhenCategoryNotFound() {
        UUID categoryId = UUID.randomUUID();
        Product product = Product.builder()
                .name("Test Product")
                .build();

        Mockito.when(productRepositoryPort.findByName("Test Product")).thenReturn(Optional.empty());
        Mockito.when(categoryRepositoryPort.findById(categoryId)).thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() -> productService.createProduct(product, categoryId))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldGetProductById() {
        UUID productId = UUID.randomUUID();
        Product product = Product.builder()
                .id(productId)
                .name("Test Product")
                .build();

        Mockito.when(productRepositoryPort.findById(productId)).thenReturn(Optional.of(product));

        Product result = productService.getProduct(productId);

        Assertions.assertThat(result.getId()).isEqualTo(productId);
        Assertions.assertThat(result.getName()).isEqualTo("Test Product");
    }

    @Test
    void shouldThrowExceptionWhenProductNotFound() {
        UUID productId = UUID.randomUUID();

        Mockito.when(productRepositoryPort.findById(productId)).thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() -> productService.getProduct(productId))
                .isInstanceOf(NotFoundException.class);
    }
}
