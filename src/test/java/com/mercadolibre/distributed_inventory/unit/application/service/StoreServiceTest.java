package com.mercadolibre.distributed_inventory.unit.application.service;

import com.mercadolibre.distributed_inventory.application.service.StoreService;
import com.mercadolibre.distributed_inventory.domain.exception.AlreadyExistsException;
import com.mercadolibre.distributed_inventory.domain.exception.NotFoundException;
import com.mercadolibre.distributed_inventory.domain.model.Store;
import com.mercadolibre.distributed_inventory.domain.port.out.StoreRepositoryPort;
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
class StoreServiceTest {

    @Mock
    private StoreRepositoryPort storeRepositoryPort;

    @InjectMocks
    private StoreService storeService;

    @Test
    void shouldCreateStoreSuccessfully() {
        Store store = Store.builder()
                .code("ST-001")
                .name("Main Store")
                .address("123 Main St")
                .build();

        Store savedStore = Store.builder()
                .id(UUID.randomUUID())
                .code("ST-001")
                .name("Main Store")
                .address("123 Main St")
                .build();

        Mockito.when(storeRepositoryPort.findByCode("ST-001")).thenReturn(Optional.empty());
        Mockito.when(storeRepositoryPort.save(store)).thenReturn(savedStore);

        Store result = storeService.createStore(store);

        Assertions.assertThat(result.getId()).isNotNull();
        Assertions.assertThat(result.getCode()).isEqualTo("ST-001");
        Assertions.assertThat(result.getName()).isEqualTo("Main Store");
    }

    @Test
    void shouldThrowExceptionWhenStoreCodeAlreadyExists() {
        Store store = Store.builder()
                .code("ST-001")
                .name("Main Store")
                .build();

        Store existingStore = Store.builder()
                .id(UUID.randomUUID())
                .code("ST-001")
                .build();

        Mockito.when(storeRepositoryPort.findByCode("ST-001")).thenReturn(Optional.of(existingStore));

        Assertions.assertThatThrownBy(() -> storeService.createStore(store))
                .isInstanceOf(AlreadyExistsException.class);
    }

    @Test
    void shouldGetStoreById() {
        UUID storeId = UUID.randomUUID();
        Store store = Store.builder()
                .id(storeId)
                .code("ST-001")
                .name("Main Store")
                .build();

        Mockito.when(storeRepositoryPort.findById(storeId)).thenReturn(Optional.of(store));

        Store result = storeService.getStore(storeId);

        Assertions.assertThat(result.getId()).isEqualTo(storeId);
        Assertions.assertThat(result.getCode()).isEqualTo("ST-001");
    }

    @Test
    void shouldThrowExceptionWhenStoreNotFound() {
        UUID storeId = UUID.randomUUID();

        Mockito.when(storeRepositoryPort.findById(storeId)).thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() -> storeService.getStore(storeId))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldUpdateStoreSuccessfully() {
        UUID storeId = UUID.randomUUID();
        Store existingStore = Store.builder()
                .id(storeId)
                .code("ST-001")
                .name("Old Name")
                .address("Old Address")
                .build();

        Store updatedStore = Store.builder()
                .id(storeId)
                .code("ST-002")
                .name("New Name")
                .address("New Address")
                .build();

        Store result = Store.builder()
                .id(storeId)
                .code("ST-002")
                .name("New Name")
                .address("New Address")
                .build();

        Mockito.when(storeRepositoryPort.findById(storeId)).thenReturn(Optional.of(existingStore));
        Mockito.when(storeRepositoryPort.findByCode("ST-002")).thenReturn(Optional.empty());
        Mockito.when(storeRepositoryPort.update(storeId, updatedStore)).thenReturn(result);

        Store updated = storeService.updateStore(storeId, updatedStore);

        Assertions.assertThat(updated.getName()).isEqualTo("New Name");
        Assertions.assertThat(updated.getCode()).isEqualTo("ST-002");
    }
}
