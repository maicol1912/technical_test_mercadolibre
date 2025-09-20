package com.mercadolibre.distributed_inventory.unit.domain.model;

import com.mercadolibre.distributed_inventory.domain.model.Category;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class CategoryTest {

    @Test
    public void shouldCreateValidCategory() {
        UUID id = UUID.randomUUID();
        String name = "Electronics";
        String description = "Electronic devices";
        LocalDateTime now = LocalDateTime.now();

        Category category = Category.builder()
                .id(id)
                .name(name)
                .description(description)
                .createdAt(now)
                .updatedAt(now)
                .build();

        Assertions.assertThat(category.getId()).isEqualTo(id);
        Assertions.assertThat(category.getName()).isEqualTo(name);
        Assertions.assertThat(category.getDescription()).isEqualTo(description);
    }
}
