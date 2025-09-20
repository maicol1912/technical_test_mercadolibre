package com.mercadolibre.distributed_inventory.utilities;

import com.mercadolibre.distributed_inventory.application.service.InventoryService;
import com.mercadolibre.distributed_inventory.domain.model.InventoryItem;
import com.mercadolibre.distributed_inventory.domain.port.out.InventoryRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.redis.host=localhost",
        "spring.redis.port=6379"
})
class RestockConcurrencyTest {

    @Autowired
    private InventoryService inventoryService; // Tu servicio que tiene el método restock

    @Autowired
    private InventoryRepositoryPort inventoryRepositoryPort;

    private UUID testStoreId;
    private UUID testProductId;

    @BeforeEach
    void setUp() {
        testStoreId = UUID.randomUUID();
        testProductId = UUID.randomUUID();

        // Limpiar cualquier inventario previo
        inventoryRepositoryPort.findByProductIdAndStoreId(testProductId, testStoreId)
                .ifPresent(item -> inventoryRepositoryPort.delete(item.getId()));
    }

    @Test
    @DisplayName("🔒 Test: Múltiples restocks concurrentes deben ser serializados por @DistributedLock")
    void testConcurrentRestockSerialization() throws Exception {
        // Given
        int numberOfConcurrentRestocks = 10;
        int quantityPerRestock = 5;
        int expectedFinalQuantity = numberOfConcurrentRestocks * quantityPerRestock;

        AtomicInteger successfulRestocks = new AtomicInteger(0);
        ConcurrentLinkedQueue<String> executionLog = new ConcurrentLinkedQueue<>();
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(numberOfConcurrentRestocks);

        // When - lanzar múltiples restocks concurrentes
        List<CompletableFuture<InventoryItem>> futures = new ArrayList<>();

        for (int i = 0; i < numberOfConcurrentRestocks; i++) {
            final int restockId = i;
            CompletableFuture<InventoryItem> future = CompletableFuture.supplyAsync(() -> {
                try {
                    // Esperar a que todos los threads estén listos
                    startLatch.await();

                    long startTime = System.currentTimeMillis();
                    executionLog.offer("Restock-" + restockId + " INICIANDO en " + startTime);

                    // Ejecutar restock (protegido por @DistributedLock)
                    InventoryItem result = inventoryService.restock(
                            testStoreId,
                            testProductId,
                            quantityPerRestock,
                            "test-actor-" + restockId,
                            "test-ref-" + restockId
                    );

                    long endTime = System.currentTimeMillis();
                    executionLog.offer("Restock-" + restockId + " COMPLETADO en " + endTime +
                            " - Stock final: " + result.getOnHand() +
                            " - Duración: " + (endTime - startTime) + "ms");

                    successfulRestocks.incrementAndGet();
                    return result;

                } catch (Exception e) {
                    executionLog.offer("Restock-" + restockId + " FALLÓ: " + e.getMessage());
                    e.printStackTrace();
                    return null;
                } finally {
                    finishLatch.countDown();
                }
            });
            futures.add(future);
        }

        // Iniciar todos los restocks al mismo tiempo
        startLatch.countDown();

        // Esperar a que terminen todos
        finishLatch.await();
        List<InventoryItem> results = futures.stream()
                .map(CompletableFuture::join)
                .filter(result -> result != null)
                .toList();

        // Then - verificar resultados
        System.out.println("=== LOG DE EJECUCIÓN CONCURRENTE ===");
        executionLog.forEach(System.out::println);

        System.out.println("\n=== RESULTADOS FINALES ===");
        System.out.println("Restocks exitosos: " + successfulRestocks.get() + "/" + numberOfConcurrentRestocks);
        System.out.println("Cantidad esperada: " + expectedFinalQuantity);

        // Verificar que todos los restocks fueron exitosos
        assertEquals(numberOfConcurrentRestocks, successfulRestocks.get(),
                "Todos los restocks deberían haber sido exitosos");
        assertEquals(numberOfConcurrentRestocks, results.size(),
                "Deberían haber " + numberOfConcurrentRestocks + " resultados exitosos");

        // Verificar el estado final del inventario
        InventoryItem finalInventory = inventoryRepositoryPort
                .findByProductIdAndStoreId(testProductId, testStoreId)
                .orElseThrow(() -> new AssertionError("El inventario final debería existir"));

        System.out.println("Stock final en BD: " + finalInventory.getOnHand());

        assertEquals(expectedFinalQuantity, finalInventory.getOnHand(),
                "El stock final debería ser la suma de todos los restocks");

        // Verificar que no hay inconsistencias en los resultados
        List<Integer> stockProgression = results.stream()
                .map(InventoryItem::getOnHand)
                .sorted()
                .toList();

        System.out.println("Progresión de stock: " + stockProgression);

        // Verificar que el stock progresa correctamente (debe ser secuencial)
        for (int i = 0; i < stockProgression.size(); i++) {
            int expectedStock = (i + 1) * quantityPerRestock;
            assertEquals(expectedStock, stockProgression.get(i).intValue(),
                    "El stock en la posición " + i + " debería ser " + expectedStock);
        }
    }

    @Test
    @DisplayName("🏃‍♂️ Test: Restock sin concurrencia (baseline)")
    void testSequentialRestock() {
        // Given
        int numberOfRestocks = 5;
        int quantityPerRestock = 10;
        int expectedFinalQuantity = numberOfRestocks * quantityPerRestock;

        // When - ejecutar restocks secuencialmente
        InventoryItem result = null;
        for (int i = 0; i < numberOfRestocks; i++) {
            result = inventoryService.restock(
                    testStoreId,
                    testProductId,
                    quantityPerRestock,
                    "sequential-actor",
                    "sequential-ref-" + i
            );
            System.out.println("Restock " + (i + 1) + " completado. Stock: " + result.getOnHand());
        }

        // Then
        assertNotNull(result, "El resultado final no debería ser null");
        assertEquals(expectedFinalQuantity, result.getOnHand(),
                "El stock final debería ser la suma de todos los restocks");
    }

    @Test
    @DisplayName("⚡ Test de Rendimiento: Medir throughput de restocks con lock")
    void testRestockThroughput() throws Exception {
        // Given
        int numberOfRestocks = 20;
        int quantityPerRestock = 1;

        long startTime = System.currentTimeMillis();
        AtomicInteger completedRestocks = new AtomicInteger(0);
        List<CompletableFuture<InventoryItem>> futures = new ArrayList<>();

        // When
        for (int i = 0; i < numberOfRestocks; i++) {
            final int restockId = i;
            CompletableFuture<InventoryItem> future = CompletableFuture.supplyAsync(() -> {
                try {
                    InventoryItem result = inventoryService.restock(
                            testStoreId,
                            testProductId,
                            quantityPerRestock,
                            "perf-actor-" + restockId,
                            "perf-ref-" + restockId
                    );
                    completedRestocks.incrementAndGet();
                    return result;
                } catch (Exception e) {
                    e.printStackTrace();
                    return null;
                }
            });
            futures.add(future);
        }

        // Esperar a que terminen todos
        List<InventoryItem> results = futures.stream()
                .map(CompletableFuture::join)
                .filter(result -> result != null)
                .toList();

        long totalTime = System.currentTimeMillis() - startTime;

        // Then
        System.out.println("=== MÉTRICAS DE RENDIMIENTO RESTOCK ===");
        System.out.println("Restocks completados: " + completedRestocks.get() + "/" + numberOfRestocks);
        System.out.println("Tiempo total: " + totalTime + "ms");
        System.out.println("Throughput: " + (completedRestocks.get() * 1000.0 / totalTime) + " restocks/sec");
        System.out.println("Tiempo promedio por restock: " + (totalTime / (double) completedRestocks.get()) + "ms");

        assertEquals(numberOfRestocks, completedRestocks.get(),
                "Todos los restocks deberían completarse");
        assertEquals(numberOfRestocks, results.size(),
                "Todos los restocks deberían ser exitosos");

        // Verificar stock final
        InventoryItem finalInventory = inventoryRepositoryPort
                .findByProductIdAndStoreId(testProductId, testStoreId)
                .orElseThrow();
        assertEquals(numberOfRestocks, finalInventory.getOnHand());
    }

    @Test
    @DisplayName("🔄 Test: Verificar que el lock permite operaciones en diferentes productos")
    void testLockScopeByProduct() throws Exception {
        // Given
        UUID product1 = UUID.randomUUID();
        UUID product2 = UUID.randomUUID();
        CountDownLatch latch = new CountDownLatch(2);
        AtomicInteger completedOps = new AtomicInteger(0);

        // When - restock de diferentes productos debería poder ejecutarse en paralelo
        CompletableFuture<InventoryItem> future1 = CompletableFuture.supplyAsync(() -> {
            try {
                InventoryItem result = inventoryService.restock(testStoreId, product1, 10, "actor1", "ref1");
                completedOps.incrementAndGet();
                return result;
            } finally {
                latch.countDown();
            }
        });

        CompletableFuture<InventoryItem> future2 = CompletableFuture.supplyAsync(() -> {
            try {
                InventoryItem result = inventoryService.restock(testStoreId, product2, 20, "actor2", "ref2");
                completedOps.incrementAndGet();
                return result;
            } finally {
                latch.countDown();
            }
        });

        latch.await();
        InventoryItem result1 = future1.join();
        InventoryItem result2 = future2.join();

        // Then
        assertEquals(2, completedOps.get(), "Ambas operaciones deberían completarse");
        assertNotNull(result1, "Resultado 1 no debería ser null");
        assertNotNull(result2, "Resultado 2 no debería ser null");
        assertEquals(10, result1.getOnHand(), "Producto 1 debería tener 10 unidades");
        assertEquals(20, result2.getOnHand(), "Producto 2 debería tener 20 unidades");
    }
}