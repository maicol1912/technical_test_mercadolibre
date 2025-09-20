package com.mercadolibre.distributed_inventory.unit.application.service;

import com.mercadolibre.distributed_inventory.application.service.TransferService;
import com.mercadolibre.distributed_inventory.domain.exception.InsufficientStockException;
import com.mercadolibre.distributed_inventory.domain.exception.InventoryOperationException;
import com.mercadolibre.distributed_inventory.domain.model.*;
import com.mercadolibre.distributed_inventory.domain.port.out.*;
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
class TransferServiceTest {

    @Mock
    private TransferRepositoryPort transferRepositoryPort;

    @Mock
    private InventoryRepositoryPort inventoryRepositoryPort;

    @Mock
    private ProductRepositoryPort productRepositoryPort;

    @Mock
    private StoreRepositoryPort storeRepositoryPort;

    @Mock
    private EventPublisherPort eventPublisher;

    @InjectMocks
    private TransferService transferService;

    @Test
    void shouldCreateTransferSuccessfully() {
        UUID fromStoreId = UUID.randomUUID();
        UUID toStoreId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        InventoryItem inventory = InventoryItem.builder()
                .available(100)
                .build();

        Store fromStore = Store.builder().id(fromStoreId).name("From Store").build();
        Store toStore = Store.builder().id(toStoreId).name("To Store").build();
        Product product = Product.builder().id(productId).name("Test Product").build();

        Transfer savedTransfer = Transfer.builder()
                .id(UUID.randomUUID())
                .fromStore(fromStore)
                .toStore(toStore)
                .product(product)
                .qty(50)
                .status(Transfer.Status.PENDING)
                .requestedBy("user1")
                .build();

        Mockito.when(inventoryRepositoryPort.findByProductIdAndStoreId(productId, fromStoreId))
                .thenReturn(Optional.of(inventory));
        Mockito.when(storeRepositoryPort.findById(fromStoreId)).thenReturn(Optional.of(fromStore));
        Mockito.when(storeRepositoryPort.findById(toStoreId)).thenReturn(Optional.of(toStore));
        Mockito.when(productRepositoryPort.findById(productId)).thenReturn(Optional.of(product));
        Mockito.when(transferRepositoryPort.save(Mockito.any(Transfer.class))).thenReturn(savedTransfer);

        Transfer result = transferService.createTransfer(fromStoreId, toStoreId, productId, 50, "user1");

        Assertions.assertThat(result.getId()).isNotNull();
        Assertions.assertThat(result.getStatus()).isEqualTo(Transfer.Status.PENDING);
        Assertions.assertThat(result.getQty()).isEqualTo(50);
    }

    @Test
    void shouldThrowExceptionWhenInsufficientStockForTransfer() {
        UUID fromStoreId = UUID.randomUUID();
        UUID toStoreId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        InventoryItem inventory = InventoryItem.builder()
                .available(20)
                .build();

        Mockito.when(inventoryRepositoryPort.findByProductIdAndStoreId(productId, fromStoreId))
                .thenReturn(Optional.of(inventory));

        Assertions.assertThatThrownBy(() ->
                transferService.createTransfer(fromStoreId, toStoreId, productId, 50, "user1")
        ).isInstanceOf(InsufficientStockException.class);
    }

    @Test
    void shouldStartTransferSuccessfully() {
        UUID transferId = UUID.randomUUID();
        UUID fromStoreId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        Store fromStore = Store.builder().id(fromStoreId).build();
        Product product = Product.builder().id(productId).build();

        Transfer transfer = Transfer.builder()
                .id(transferId)
                .status(Transfer.Status.PENDING)
                .fromStore(fromStore)
                .product(product)
                .qty(30)
                .build();

        InventoryItem inventory = InventoryItem.builder()
                .available(50)
                .reserved(0)
                .version(1L)
                .build();

        Mockito.when(transferRepositoryPort.findById(transferId)).thenReturn(Optional.of(transfer));
        Mockito.when(inventoryRepositoryPort.findByProductIdAndStoreIdWithLock(productId, fromStoreId))
                .thenReturn(Optional.of(inventory));
        Mockito.when(inventoryRepositoryPort.saveWithLock(Mockito.any(InventoryItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        Mockito.when(transferRepositoryPort.save(Mockito.any(Transfer.class)))
                .thenAnswer(invocation -> {
                    Transfer t = invocation.getArgument(0);
                    t.setStatus(Transfer.Status.IN_TRANSIT);
                    return t;
                });

        Transfer result = transferService.startTransfer(transferId, "operator1");

        Assertions.assertThat(result.getStatus()).isEqualTo(Transfer.Status.IN_TRANSIT);
    }

    @Test
    void shouldThrowExceptionWhenStartingNonPendingTransfer() {
        UUID transferId = UUID.randomUUID();
        Transfer transfer = Transfer.builder()
                .id(transferId)
                .status(Transfer.Status.COMPLETED)
                .build();

        Mockito.when(transferRepositoryPort.findById(transferId)).thenReturn(Optional.of(transfer));

        Assertions.assertThatThrownBy(() -> transferService.startTransfer(transferId, "operator1"))
                .isInstanceOf(InventoryOperationException.class);
    }
}
