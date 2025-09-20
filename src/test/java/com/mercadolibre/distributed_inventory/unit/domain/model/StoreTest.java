package com.mercadolibre.distributed_inventory.unit.domain.model;

import com.mercadolibre.distributed_inventory.domain.model.Store;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class StoreTest {

    @Test
    public void shouldCreateValidStore() {
        UUID storeId = UUID.randomUUID();
        String code = "ST-001";
        String name = "Main Store";
        String address = "123 Main Street";

        Store store = Store.builder()
                .id(storeId)
                .code(code)
                .name(name)
                .address(address)
                .build();

        Assertions.assertThat(store.getId()).isEqualTo(storeId);
        Assertions.assertThat(store.getCode()).isEqualTo(code);
        Assertions.assertThat(store.getName()).isEqualTo(name);
        Assertions.assertThat(store.getAddress()).isEqualTo(address);
    }
}

