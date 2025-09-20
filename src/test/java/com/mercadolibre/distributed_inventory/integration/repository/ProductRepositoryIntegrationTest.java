package com.mercadolibre.distributed_inventory.integration.repository;

import com.mercadolibre.distributed_inventory.domain.model.Category;
import com.mercadolibre.distributed_inventory.domain.model.Product;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.CategoryMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.ProductMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.CategoryEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.ProductEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.CategoryRepository;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.ProductRepository;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.adapter.ProductRepositoryAdapter;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import java.util.Optional;
import java.util.UUID;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ProductRepositoryIntegrationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ProductRepository productJpaRepository;

    @Autowired
    private CategoryRepository categoryJpaRepository;

    private ProductRepositoryAdapter productRepository;
    private ProductMapper productMapper;
    private CategoryMapper categoryMapper;

    @BeforeEach
    void setUp() {
        categoryMapper = new CategoryMapper();
        productMapper = new ProductMapper(categoryMapper);
        productRepository = new ProductRepositoryAdapter(productJpaRepository, categoryJpaRepository,productMapper);
    }

    @Test
    void shouldSaveAndFindProduct() {
        CategoryEntity categoryEntity = CategoryEntity.builder()
                .name("Electronics")
                .description("Electronic devices")
                .build();
        categoryEntity = entityManager.persistAndFlush(categoryEntity);

        Category category = categoryMapper.entityToDomain(categoryEntity);

        Product product = Product.builder()
                .sku("TEST-001")
                .name("Test Product")
                .description("Test Description")
                .price(99.99)
                .build();

        Product saved = productRepository.save(product, category.getId());
        Optional<Product> found = productRepository.findById(saved.getId());

        Assertions.assertThat(found).isPresent();
        Assertions.assertThat(found.get().getSku()).isEqualTo("TEST-001");
        Assertions.assertThat(found.get().getName()).isEqualTo("Test Product");
        Assertions.assertThat(found.get().getPrice()).isEqualTo(99.99);
        Assertions.assertThat(found.get().getCategory().getName()).isEqualTo("Electronics");
    }

    @Test
    void shouldFindBySku() {
        CategoryEntity categoryEntity = CategoryEntity.builder()
                .name("Books")
                .description("Book collection")
                .build();
        categoryEntity = entityManager.persistAndFlush(categoryEntity);

        ProductEntity entity = ProductEntity.builder()
                .sku("BOOK-001")
                .name("Test Book")
                .description("Test book description")
                .price(29.99)
                .category(categoryEntity)
                .build();
        entityManager.persistAndFlush(entity);

        Optional<Product> found = productRepository.findBySku("BOOK-001");

        Assertions.assertThat(found).isPresent();
        Assertions.assertThat(found.get().getName()).isEqualTo("Test Book");
    }

    @Test
    void shouldFindByName() {
        CategoryEntity categoryEntity = CategoryEntity.builder()
                .name("Clothing")
                .description("Clothing items")
                .build();
        categoryEntity = entityManager.persistAndFlush(categoryEntity);

        ProductEntity entity = ProductEntity.builder()
                .sku("SHIRT-001")
                .name("Blue Shirt")
                .description("Blue cotton shirt")
                .price(39.99)
                .category(categoryEntity)
                .build();
        entityManager.persistAndFlush(entity);

        Optional<Product> found = productRepository.findByName("Blue Shirt");

        Assertions.assertThat(found).isPresent();
        Assertions.assertThat(found.get().getSku()).isEqualTo("SHIRT-001");
    }

    @Test
    void shouldReturnEmptyWhenNotFound() {
        Optional<Product> found = productRepository.findBySku("NON-EXISTENT");

        Assertions.assertThat(found).isEmpty();
    }
}