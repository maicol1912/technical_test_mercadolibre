package com.mercadolibre.distributed_inventory.unit.application.service;

import com.mercadolibre.distributed_inventory.application.service.InventoryService;
import com.mercadolibre.distributed_inventory.domain.event.InventoryAdjustedEvent;
import com.mercadolibre.distributed_inventory.domain.event.InventoryRestockedEvent;
import com.mercadolibre.distributed_inventory.domain.exception.InventoryOperationException;
import com.mercadolibre.distributed_inventory.domain.model.InventoryItem;
import com.mercadolibre.distributed_inventory.domain.model.InventoryTransaction;
import com.mercadolibre.distributed_inventory.domain.port.out.InventoryRepositoryPort;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.event.EventPublisherPort;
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
class InventoryServiceTest {

    @Mock
    private InventoryRepositoryPort inventoryRepositoryPort;

    @Mock
    private EventPublisherPort eventPublisher;

    @InjectMocks
    private InventoryService inventoryService;

    @Test
    public void shouldAdjustStockSuccessfully() {
        UUID storeId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        InventoryItem existingItem = InventoryItem.builder()
                .id(UUID.randomUUID())
                .productId(productId)
                .storeId(storeId)
                .onHand(100)
                .available(100)
                .reserved(0)
                .committed(0)
                .version(1L)
                .build();

        Mockito.when(inventoryRepositoryPort.findByProductIdAndStoreIdWithLock(productId, storeId))
                .thenReturn(Optional.of(existingItem));
        Mockito.when(inventoryRepositoryPort.saveWithLock(Mockito.any(InventoryItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        
        InventoryItem result = inventoryService.adjustStock(
                storeId, productId, 50, "admin", "ADJ-001"
        );
        
        Assertions.assertThat(result.getOnHand()).isEqualTo(150);
        Assertions.assertThat(result.getAvailable()).isEqualTo(150);
        Mockito.verify(eventPublisher).publish(Mockito.any(InventoryAdjustedEvent.class));
        Mockito.verify(inventoryRepositoryPort).saveTransaction(Mockito.any(InventoryTransaction.class));
    }

    @Test
    public void shouldCreateNewInventoryItemWhenNotExists() {
        UUID storeId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        Mockito.when(inventoryRepositoryPort.findByProductIdAndStoreIdWithLock(productId, storeId))
                .thenReturn(Optional.empty());
        Mockito.when(inventoryRepositoryPort.saveWithLock(Mockito.any(InventoryItem.class)))
                .thenAnswer(invocation -> {
                    InventoryItem item = invocation.getArgument(0);
                    item.setId(UUID.randomUUID());
                    return item;
                });
        
        InventoryItem result = inventoryService.adjustStock(
                storeId, productId, 10, "admin", "ADJ-002"
        );
        
        Assertions.assertThat(result.getProductId()).isEqualTo(productId);
        Assertions.assertThat(result.getStoreId()).isEqualTo(storeId);
        Assertions.assertThat(result.getOnHand()).isEqualTo(10);
    }

    @Test
    public void shouldThrowExceptionForNegativeAdjustmentResultingInNegativeStock() {
        UUID storeId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        InventoryItem existingItem = InventoryItem.builder()
                .onHand(10)
                .available(10)
                .build();

        Mockito.when(inventoryRepositoryPort.findByProductIdAndStoreIdWithLock(productId, storeId))
                .thenReturn(Optional.of(existingItem));
        
        Assertions.assertThatThrownBy(() ->
                inventoryService.adjustStock(storeId, productId, -20, "admin", "ADJ-003")
        ).isInstanceOf(InventoryOperationException.class);
    }

    @Test
    public void shouldRestockSuccessfully() {
        UUID storeId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        InventoryItem existingItem = InventoryItem.builder()
                .id(UUID.randomUUID())
                .onHand(50)
                .available(30)
                .reserved(20)
                .committed(0)
                .version(1L)
                .build();

        Mockito.when(inventoryRepositoryPort.findByProductIdAndStoreIdWithLock(productId, storeId))
                .thenReturn(Optional.of(existingItem));
        Mockito.when(inventoryRepositoryPort.saveWithLock(Mockito.any(InventoryItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        
        InventoryItem result = inventoryService.restock(
                storeId, productId, 25, "supplier", "PO-001"
        );
        
        Assertions.assertThat(result.getOnHand()).isEqualTo(75);
        Assertions.assertThat(result.getAvailable()).isEqualTo(55);
        Mockito.verify(eventPublisher).publish(Mockito.any(InventoryRestockedEvent.class));
    }
}
