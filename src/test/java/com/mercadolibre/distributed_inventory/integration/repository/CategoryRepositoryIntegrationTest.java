package com.mercadolibre.distributed_inventory.integration.repository;

import com.mercadolibre.distributed_inventory.domain.model.Category;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.CategoryMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.CategoryEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.CategoryRepository;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.adapter.CategoryRepositoryAdapter;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import java.util.Optional;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class CategoryRepositoryIntegrationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CategoryRepository categoryJpaRepository;

    private CategoryRepositoryAdapter categoryRepository;
    private CategoryMapper categoryMapper;

    @BeforeEach
    void setUp() {
        categoryMapper = new CategoryMapper();
        categoryRepository = new CategoryRepositoryAdapter(categoryJpaRepository, categoryMapper);
    }

    @Test
    void shouldSaveAndFindCategory() {
        Category category = Category.builder()
                .name("Electronics")
                .description("Electronic devices")
                .build();

        Category saved = categoryRepository.save(category);
        Optional<Category> found = categoryRepository.findById(saved.getId());

        Assertions.assertThat(found).isPresent();
        Assertions.assertThat(found.get().getName()).isEqualTo("Electronics");
        Assertions.assertThat(found.get().getDescription()).isEqualTo("Electronic devices");
    }

    @Test
    void shouldFindByName() {
        CategoryEntity entity = CategoryEntity.builder()
                .name("Books")
                .description("Book collection")
                .build();
        entityManager.persistAndFlush(entity);
        
        Optional<Category> found = categoryRepository.findByName("Books");
        
        Assertions.assertThat(found).isPresent();
        Assertions.assertThat(found.get().getName()).isEqualTo("Books");
    }

    @Test
    void shouldReturnEmptyWhenNotFound() {
        Optional<Category> found = categoryRepository.findByName("NonExistent");
        
        Assertions.assertThat(found).isEmpty();
    }

    @Test
    void shouldDeleteCategory() {
        Category category = Category.builder()
                .name("ToDelete")
                .description("Category to delete")
                .build();
        Category saved = categoryRepository.save(category);
        
        categoryRepository.delete(saved.getId());
        
        Optional<Category> found = categoryRepository.findById(saved.getId());
        Assertions.assertThat(found).isEmpty();
    }
}
