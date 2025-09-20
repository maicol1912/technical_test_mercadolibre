package com.mercadolibre.distributed_inventory.unit.application.service;

import com.mercadolibre.distributed_inventory.application.service.CategoryService;
import com.mercadolibre.distributed_inventory.domain.exception.AlreadyExistsException;
import com.mercadolibre.distributed_inventory.domain.model.Category;
import com.mercadolibre.distributed_inventory.domain.port.out.CategoryRepositoryPort;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepositoryPort categoryRepositoryPort;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void shouldCreateCategorySuccessfully() {
        Category category = Category.builder()
                .name("Electronics")
                .description("Electronic devices")
                .build();

        Category savedCategory = Category.builder()
                .id(UUID.randomUUID())
                .name("Electronics")
                .description("Electronic devices")
                .createdAt(LocalDateTime.now())
                .build();

        Mockito.when(categoryRepositoryPort.findByName("Electronics")).thenReturn(Optional.empty());
        Mockito.when(categoryRepositoryPort.save(category)).thenReturn(savedCategory);
        
        Category result = categoryService.createCategory(category);
        
        Assertions.assertThat(result.getId()).isNotNull();
        Assertions.assertThat(result.getName()).isEqualTo("Electronics");
    }

    @Test
    void shouldThrowExceptionWhenCategoryNameAlreadyExists() {
        Category category = Category.builder()
                .name("Electronics")
                .build();

        Category existingCategory = Category.builder()
                .id(UUID.randomUUID())
                .name("Electronics")
                .build();

        Mockito.when(categoryRepositoryPort.findByName("Electronics")).thenReturn(Optional.of(existingCategory));
        
        Assertions.assertThatThrownBy(() -> categoryService.createCategory(category))
                .isInstanceOf(AlreadyExistsException.class);
    }
}
