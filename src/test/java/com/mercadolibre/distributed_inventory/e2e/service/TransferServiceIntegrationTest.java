package com.mercadolibre.distributed_inventory.e2e.service;

import com.mercadolibre.distributed_inventory.domain.exception.InsufficientStockException;
import com.mercadolibre.distributed_inventory.domain.exception.InventoryOperationException;
import com.mercadolibre.distributed_inventory.domain.model.*;
import com.mercadolibre.distributed_inventory.domain.port.in.InventoryUseCase;
import com.mercadolibre.distributed_inventory.domain.port.in.TransferUseCase;
import com.mercadolibre.distributed_inventory.domain.port.out.*;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TransferServiceIntegrationTest {

    @Autowired
    private TransferUseCase transferService;

    @Autowired
    private InventoryUseCase inventoryService;

    @Autowired
    private CategoryRepositoryPort categoryRepository;

    @Autowired
    private ProductRepositoryPort productRepository;

    @Autowired
    private StoreRepositoryPort storeRepository;

    @Autowired
    private InventoryRepositoryPort inventoryRepository;

    private UUID fromStoreId;
    private UUID toStoreId;
    private UUID productId;

    @BeforeEach
    void setUp() {
        Category category = categoryRepository.save(
                Category.builder()
                        .name("Test Category " + UUID.randomUUID())
                        .description("Test")
                        .build()
        );

        Store fromStore = storeRepository.save(
                Store.builder()
                        .code("FROM-" + UUID.randomUUID())
                        .name("From Store")
                        .address("From Address")
                        .build()
        );
        fromStoreId = fromStore.getId();

        Store toStore = storeRepository.save(
                Store.builder()
                        .code("TO-" + UUID.randomUUID())
                        .name("To Store")
                        .address("To Address")
                        .build()
        );
        toStoreId = toStore.getId();

        Product product = productRepository.save(
                Product.builder()
                        .sku("PROD-" + UUID.randomUUID())
                        .name("Test Product")
                        .description("Test Product")
                        .price(50.0)
                        .build(),
                category.getId()
        );
        productId = product.getId();

        inventoryService.restock(fromStoreId, productId, 100, "system", "INITIAL");
    }

    @Test
    void shouldCompleteTransferLifecycle() {
        // 1️⃣ Crear transfer
        Transfer transfer = transferService.createTransfer(
                fromStoreId, toStoreId, productId, 30, "admin"
        );

        Assertions.assertThat(transfer.getStatus()).isEqualTo(Transfer.Status.PENDING);
        Assertions.assertThat(transfer.getQty()).isEqualTo(30);

        // 2️⃣ Iniciar transfer
        Transfer startedTransfer = transferService.startTransfer(transfer.getId(), "operator");
        Assertions.assertThat(startedTransfer.getStatus()).isEqualTo(Transfer.Status.IN_TRANSIT);

        // 3️⃣ Verificar inventario de origen reservado
        StockAvailability sourceStock = inventoryService.getStockAvailability(productId, fromStoreId);
        Assertions.assertThat(sourceStock.getAvailable()).isEqualTo(70);
        Assertions.assertThat(sourceStock.getTotal()).isEqualTo(100);

        // 4️⃣ Completar transfer
        Transfer completedTransfer = transferService.completeTransfer(transfer.getId(), "operator");
        Assertions.assertThat(completedTransfer.getStatus()).isEqualTo(Transfer.Status.COMPLETED);

        // 5️⃣ Verificar inventarios finales
        StockAvailability finalSourceStock = inventoryService.getStockAvailability(productId, fromStoreId);
        StockAvailability destStock = inventoryService.getStockAvailability(productId, toStoreId);

        Assertions.assertThat(finalSourceStock.getTotal()).isEqualTo(70); // 100 - 30
        Assertions.assertThat(destStock.getTotal()).isEqualTo(30); // recibido 30

    }

    @Test
    void shouldThrowExceptionWhenTransferringInsufficientStock() {
        Assertions.assertThatThrownBy(() ->
                transferService.createTransfer(fromStoreId, toStoreId, productId, 150, "admin")
        ).isInstanceOf(InsufficientStockException.class);
    }

    @Test
    void shouldThrowExceptionWhenStartingCompletedTransfer() {
        Transfer transfer = transferService.createTransfer(
                fromStoreId, toStoreId, productId, 20, "admin"
        );

        transferService.startTransfer(transfer.getId(), "operator");
        transferService.completeTransfer(transfer.getId(), "operator");

        Assertions.assertThatThrownBy(() ->
                transferService.startTransfer(transfer.getId(), "operator")
        ).isInstanceOf(InventoryOperationException.class);
    }

    @Test
    void shouldFailTransferAndReleaseStock() {
        Transfer transfer = transferService.createTransfer(
                fromStoreId, toStoreId, productId, 25, "admin"
        );

        Transfer startedTransfer = transferService.startTransfer(transfer.getId(), "operator");

        // Verify stock is reserved
        StockAvailability stockBeforeFail = inventoryService.getStockAvailability(productId, fromStoreId);
        Assertions.assertThat(stockBeforeFail.getAvailable()).isEqualTo(75);

        Transfer failedTransfer = transferService.failTransfer(transfer.getId(), "operator");
        Assertions.assertThat(failedTransfer.getStatus()).isEqualTo(Transfer.Status.FAILED);

        // Verify stock is released
        StockAvailability stockAfterFail = inventoryService.getStockAvailability(productId, fromStoreId);
        Assertions.assertThat(stockAfterFail.getAvailable()).isEqualTo(100);
    }

    @Test
    void shouldFilterTransfersByStatus() {
        Transfer pendingTransfer = transferService.createTransfer(
                fromStoreId, toStoreId, productId, 10, "admin"
        );

        Transfer inTransitTransfer = transferService.createTransfer(
                fromStoreId, toStoreId, productId, 15, "admin"
        );
        transferService.startTransfer(inTransitTransfer.getId(), "operator");

        List<Transfer> pendingTransfers = transferService.getAllTransfers(
                null, null, Transfer.Status.PENDING
        );

        List<Transfer> inTransitTransfers = transferService.getAllTransfers(
                null, null, Transfer.Status.IN_TRANSIT
        );

        Assertions.assertThat(pendingTransfers).hasSize(1);
        Assertions.assertThat(pendingTransfers.get(0).getId()).isEqualTo(pendingTransfer.getId());

        Assertions.assertThat(inTransitTransfers).hasSize(1);
        Assertions.assertThat(inTransitTransfers.get(0).getId()).isEqualTo(inTransitTransfer.getId());
    }
}
