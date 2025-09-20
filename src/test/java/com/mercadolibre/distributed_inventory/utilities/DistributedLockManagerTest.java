package com.mercadolibre.distributed_inventory.utilities;

import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.lock.DistributedLockManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.TestPropertySource;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.IntStream;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
        "spring.redis.host=localhost",
        "spring.redis.port=6379"
})
class DistributedLockManagerTest {

    @Autowired
    private DistributedLockManager lockManager;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private static final String TEST_LOCK_KEY = "test-lock";

    @BeforeEach
    void setUp() {
        redisTemplate.delete("inventory_lock:" + TEST_LOCK_KEY);
    }

    @Test
    @DisplayName("🔒 Test Básico: Lock debe adquirirse y liberarse correctamente")
    void testBasicLockAcquisitionAndRelease() {
        Duration waitTimeout = Duration.ofSeconds(5);
        Duration leaseTime = Duration.ofSeconds(10);

        boolean acquired = lockManager.acquireLock(TEST_LOCK_KEY, waitTimeout, leaseTime);

        assertTrue(acquired, "El lock debería adquirirse exitosamente");
        assertTrue(lockManager.isLockActive(TEST_LOCK_KEY), "El lock debería estar activo");

        lockManager.releaseLock(TEST_LOCK_KEY);
        assertFalse(lockManager.isLockActive(TEST_LOCK_KEY), "El lock debería estar inactivo después del release");
    }

    @Test
    @DisplayName("🚫 Test: Segundo thread no debe poder adquirir lock mientras esté activo")
    void testLockExclusivity() throws Exception {
        Duration waitTimeout = Duration.ofMillis(500);
        Duration leaseTime = Duration.ofSeconds(5);
        AtomicInteger acquisitionCount = new AtomicInteger(0);

        boolean firstAcquisition = lockManager.acquireLock(TEST_LOCK_KEY, waitTimeout, leaseTime);
        assertTrue(firstAcquisition, "Primer thread debería adquirir el lock");
        acquisitionCount.incrementAndGet();

        try {
            CompletableFuture<Boolean> secondAcquisition = CompletableFuture.supplyAsync(() -> {
                boolean acquired = lockManager.acquireLock(TEST_LOCK_KEY, waitTimeout, leaseTime);
                if (acquired) {
                    acquisitionCount.incrementAndGet();
                    lockManager.releaseLock(TEST_LOCK_KEY);
                }
                return acquired;
            });

            Boolean result = secondAcquisition.get();
            assertFalse(result, "Segundo thread NO debería poder adquirir el lock");
            assertEquals(1, acquisitionCount.get(), "Solo un thread debería haber adquirido el lock");

        } finally {
            lockManager.releaseLock(TEST_LOCK_KEY);
        }
    }

    @Test
    @DisplayName("🔄 Test de Concurrencia: Solo un thread debe ejecutar la sección crítica")
    void testConcurrentAccess() throws Exception {
        int numberOfThreads = 10;
        Duration waitTimeout = Duration.ofSeconds(30);
        Duration leaseTime = Duration.ofSeconds(5);

        AtomicInteger criticalSectionCounter = new AtomicInteger(0);
        AtomicInteger successfulAcquisitions = new AtomicInteger(0);
        ConcurrentLinkedQueue<String> executionOrder = new ConcurrentLinkedQueue<>();
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(numberOfThreads);

        List<CompletableFuture<Void>> futures = IntStream.range(0, numberOfThreads)
                .mapToObj(i -> CompletableFuture.runAsync(() -> {
                    try {
                        startLatch.await();

                        String threadName = "Thread-" + i;
                        long startTime = System.currentTimeMillis();

                        boolean acquired = lockManager.acquireLock(TEST_LOCK_KEY, waitTimeout, leaseTime);

                        if (acquired) {
                            try {
                                successfulAcquisitions.incrementAndGet();
                                executionOrder.offer(threadName + " - START: " + (System.currentTimeMillis() - startTime) + "ms");

                                int currentValue = criticalSectionCounter.get();
                                Thread.sleep(50);
                                criticalSectionCounter.set(currentValue + 1);

                                executionOrder.offer(threadName + " - END: " + criticalSectionCounter.get());

                            } finally {
                                lockManager.releaseLock(TEST_LOCK_KEY);
                            }
                        } else {
                            executionOrder.offer(threadName + " - FAILED to acquire lock");
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    } finally {
                        finishLatch.countDown();
                    }
                }))
                .toList();

        startLatch.countDown();

        finishLatch.await();
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        System.out.println("=== RESULTADOS DEL TEST DE CONCURRENCIA ===");
        System.out.println("Threads que adquirieron el lock: " + successfulAcquisitions.get());
        System.out.println("Valor final del contador: " + criticalSectionCounter.get());
        System.out.println("Orden de ejecución:");
        executionOrder.forEach(System.out::println);

        assertTrue(successfulAcquisitions.get() > 0, "Al menos un thread debería haber adquirido el lock");
        assertEquals(successfulAcquisitions.get(), criticalSectionCounter.get(),
                "El contador debería incrementarse exactamente una vez por cada adquisición exitosa");

        await().atMost(Duration.ofSeconds(10))
                .untilAsserted(() -> assertEquals(numberOfThreads, successfulAcquisitions.get(),
                        "Todos los threads deberían haber podido adquirir el lock eventualmente"));
    }

    @Test
    @DisplayName("⏱️ Test de Timeout: Lock debe fallar después del timeout")
    void testLockTimeout() throws Exception {
        Duration shortTimeout = Duration.ofMillis(200);
        Duration leaseTime = Duration.ofSeconds(5);

        boolean firstAcquisition = lockManager.acquireLock(TEST_LOCK_KEY, Duration.ofSeconds(5), leaseTime);
        assertTrue(firstAcquisition, "Primer thread debería adquirir el lock");

        try {
            long startTime = System.currentTimeMillis();
            boolean secondAcquisition = lockManager.acquireLock(TEST_LOCK_KEY, shortTimeout, leaseTime);
            long elapsedTime = System.currentTimeMillis() - startTime;

            assertFalse(secondAcquisition, "Segundo thread NO debería adquirir el lock");
            assertTrue(elapsedTime >= shortTimeout.toMillis() - 50,
                    "Debería haber esperado al menos el tiempo de timeout");
            assertTrue(elapsedTime < shortTimeout.toMillis() + 1000,
                    "No debería haber esperado mucho más que el timeout");

        } finally {
            lockManager.releaseLock(TEST_LOCK_KEY);
        }
    }

    @Test
    @DisplayName("🔄 Test de Serialización: Operaciones deben ejecutarse secuencialmente")
    void testSerialization() throws Exception {
        int numberOfOperations = 5;
        Duration waitTimeout = Duration.ofSeconds(30);
        Duration leaseTime = Duration.ofSeconds(5);

        AtomicLong lastOperationEndTime = new AtomicLong(0);
        ConcurrentLinkedQueue<String> timeline = new ConcurrentLinkedQueue<>();
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        CountDownLatch startLatch = new CountDownLatch(1);

        for (int i = 0; i < numberOfOperations; i++) {
            final int operationId = i;
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                try {
                    startLatch.await();

                    long operationStart = System.currentTimeMillis();
                    boolean acquired = lockManager.acquireLock(TEST_LOCK_KEY, waitTimeout, leaseTime);

                    if (acquired) {
                        try {
                            long criticalSectionStart = System.currentTimeMillis();
                            timeline.offer("Op" + operationId + " - ENTER: " + criticalSectionStart);

                            Thread.sleep(100);

                            long criticalSectionEnd = System.currentTimeMillis();
                            timeline.offer("Op" + operationId + " - EXIT: " + criticalSectionEnd);

                            long previousEndTime = lastOperationEndTime.getAndSet(criticalSectionEnd);
                            if (previousEndTime > 0) {
                                assertTrue(criticalSectionStart >= previousEndTime - 10,
                                        "La operación " + operationId + " no debería solaparse con la anterior");
                            }

                        } finally {
                            lockManager.releaseLock(TEST_LOCK_KEY);
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            futures.add(future);
        }

        startLatch.countDown();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        System.out.println("=== TIMELINE DE SERIALIZACIÓN ===");
        timeline.forEach(System.out::println);

        assertEquals(numberOfOperations * 2, timeline.size(),
                "Deberían haber " + (numberOfOperations * 2) + " eventos (ENTER + EXIT por operación)");
    }

    @Test
    @DisplayName("🏃‍♂️ Test de Rendimiento: Medir throughput con lock")
    void testPerformance() throws Exception {
        int numberOfOperations = 20;
        Duration waitTimeout = Duration.ofSeconds(60);
        Duration leaseTime = Duration.ofSeconds(5);

        AtomicInteger completedOperations = new AtomicInteger(0);
        List<CompletableFuture<Long>> futures = new ArrayList<>();
        long testStartTime = System.currentTimeMillis();

        for (int i = 0; i < numberOfOperations; i++) {
            CompletableFuture<Long> future = CompletableFuture.supplyAsync(() -> {
                long operationStart = System.currentTimeMillis();

                boolean acquired = lockManager.acquireLock(TEST_LOCK_KEY, waitTimeout, leaseTime);
                if (acquired) {
                    try {
                        Thread.sleep(10);
                        completedOperations.incrementAndGet();
                        return System.currentTimeMillis() - operationStart;
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return -1L;
                    } finally {
                        lockManager.releaseLock(TEST_LOCK_KEY);
                    }
                }
                return -1L;
            });
            futures.add(future);
        }

        List<Long> operationTimes = futures.stream()
                .map(CompletableFuture::join)
                .filter(time -> time > 0)
                .sorted()
                .toList();

        long totalTestTime = System.currentTimeMillis() - testStartTime;

        System.out.println("=== MÉTRICAS DE RENDIMIENTO ===");
        System.out.println("Operaciones completadas: " + completedOperations.get() + "/" + numberOfOperations);
        System.out.println("Tiempo total del test: " + totalTestTime + "ms");
        System.out.println("Throughput: " + (completedOperations.get() * 1000.0 / totalTestTime) + " ops/sec");
        System.out.println("Tiempo promedio por operación: " + operationTimes.stream().mapToLong(Long::longValue).average().orElse(0) + "ms");
        System.out.println("Tiempo mínimo: " + operationTimes.get(0) + "ms");
        System.out.println("Tiempo máximo: " + operationTimes.get(operationTimes.size() - 1) + "ms");

        assertEquals(numberOfOperations, completedOperations.get(),
                "Todas las operaciones deberían completarse exitosamente");
        assertTrue(totalTestTime < 30000, "El test no debería tomar más de 30 segundos");
    }
}