package com.mercadolibre.distributed_inventory.unit.domain.model;

import com.mercadolibre.distributed_inventory.domain.model.Category;
import com.mercadolibre.distributed_inventory.domain.model.Product;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class ProductTest {

    @Test
    public void shouldCreateValidProduct() {
        UUID productId = UUID.randomUUID();
        Category category = Category.builder()
                .id(UUID.randomUUID())
                .name("Electronics")
                .build();

        Product product = Product.builder()
                .id(productId)
                .sku("TEST-001")
                .name("Test Product")
                .description("Test Description")
                .category(category)
                .price(99.99)
                .build();

        Assertions.assertThat(product.getId()).isEqualTo(productId);
        Assertions.assertThat(product.getSku()).isEqualTo("TEST-001");
        Assertions.assertThat(product.getName()).isEqualTo("Test Product");
        Assertions.assertThat(product.getDescription()).isEqualTo("Test Description");
        Assertions.assertThat(product.getCategory()).isEqualTo(category);
        Assertions.assertThat(product.getPrice()).isEqualTo(99.99);
    }
}

