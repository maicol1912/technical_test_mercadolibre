package com.mercadolibre.distributed_inventory.e2e.service;

import com.mercadolibre.distributed_inventory.domain.model.*;
import com.mercadolibre.distributed_inventory.domain.port.in.InventoryUseCase;
import com.mercadolibre.distributed_inventory.domain.port.out.CategoryRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.InventoryRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.ProductRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.StoreRepositoryPort;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.InventoryTransactionEntity;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@SpringBootTest
@Transactional
@ActiveProfiles("test")
class InventoryServiceIntegrationTest {

    @Autowired
    private InventoryUseCase inventoryService;

    @Autowired
    private InventoryRepositoryPort inventoryRepository;

    @Autowired
    private CategoryRepositoryPort categoryRepository;

    @Autowired
    private ProductRepositoryPort productRepository;

    @Autowired
    private StoreRepositoryPort storeRepository;

    @PersistenceContext
    private EntityManager entityManager;

    private UUID storeId;
    private UUID productId;

    @BeforeEach
    void setUp() {
        Category category = categoryRepository.save(
                Category.builder()
                        .name("Test Category " + UUID.randomUUID())
                        .description("Test")
                        .build()
        );

        Store store = storeRepository.save(
                Store.builder()
                        .code("TEST01-" + UUID.randomUUID())
                        .name("Test Store")
                        .address("Test Address")
                        .build()
        );
        storeId = store.getId();

        Product product = productRepository.save(
                Product.builder()
                        .sku("TEST001-" + UUID.randomUUID())
                        .name("Test Product")
                        .description("Test Product")
                        .price(50.0)
                        .build(),
                category.getId()
        );
        productId = product.getId();
    }

    @Test
    void shouldAdjustStockAndCreateTransactionHistory() {
        int initialStock = 100;
        int adjustment = 25;
        
        inventoryService.restock(storeId, productId, initialStock, "system", "INITIAL");
        
        InventoryItem result = inventoryService.adjustStock(
                storeId, productId, adjustment, "admin", "ADJ-001"
        );
        
        Assertions.assertThat(result.getOnHand()).isEqualTo(125);
        Assertions.assertThat(result.getAvailable()).isEqualTo(125);
        
        entityManager.flush();
        
        List<InventoryTransactionEntity> transactions = entityManager
                .createQuery("SELECT t FROM InventoryTransactionEntity t WHERE t.productId = :productId ORDER BY t.createdAt",
                        InventoryTransactionEntity.class)
                .setParameter("productId", productId)
                .getResultList();

        Assertions.assertThat(transactions).hasSize(2);
        
        boolean hasAdjustTransaction = transactions.stream().anyMatch(t ->
                t.getType().name().equals("ADJUST_INCREASE") &&
                        t.getQuantity() == 25 &&
                        "admin".equals(t.getActor())
        );
        Assertions.assertThat(hasAdjustTransaction).isTrue();
    }

    @Test
    void shouldMaintainInventoryConsistency() {
        inventoryService.restock(storeId, productId, 100, "system", "INITIAL");
        
        inventoryService.adjustStock(storeId, productId, -10, "admin", "ADJ-001");
        inventoryService.restock(storeId, productId, 30, "supplier", "PO-001");
        inventoryService.adjustStock(storeId, productId, 5, "admin", "ADJ-002");
        
        StockAvailability availability = inventoryService.getStockAvailability(productId, storeId);
        Assertions.assertThat(availability.getTotal()).isEqualTo(125);
        Assertions.assertThat(availability.getAvailable()).isEqualTo(125);
    }

    @Test
    void shouldHandleConcurrentStockAdjustmentsOnNewProduct() throws InterruptedException {
        int numberOfThreads = 5;
        int adjustmentPerThread = 10;
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch latch = new CountDownLatch(numberOfThreads);
        List<Exception> exceptions = Collections.synchronizedList(new ArrayList<>());
        List<InventoryItem> results = Collections.synchronizedList(new ArrayList<>());
        
        for (int i = 0; i < numberOfThreads; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    InventoryItem result = inventoryService.adjustStock(
                            storeId, productId, adjustmentPerThread,
                            "thread-" + threadId, "ADJ-" + threadId
                    );
                    results.add(result);
                } catch (Exception e) {
                    exceptions.add(e);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(30, TimeUnit.SECONDS);
        executor.shutdown();
        
        System.out.println("Exceptions: " + exceptions.size());
        System.out.println("Successful operations: " + results.size());

        StockAvailability availability = inventoryService.getStockAvailability(productId, storeId);
        
        int expectedTotal = results.size() * adjustmentPerThread;
        Assertions.assertThat(availability.getTotal()).isEqualTo(expectedTotal);
    }
}