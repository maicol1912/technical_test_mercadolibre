package com.mercadolibre.distributed_inventory.e2e.service;

import com.mercadolibre.distributed_inventory.domain.exception.InsufficientStockException;
import com.mercadolibre.distributed_inventory.domain.exception.InvalidReservationException;
import com.mercadolibre.distributed_inventory.domain.model.Category;
import com.mercadolibre.distributed_inventory.domain.model.InventoryItem;
import com.mercadolibre.distributed_inventory.domain.model.Product;
import com.mercadolibre.distributed_inventory.domain.model.Store;
import com.mercadolibre.distributed_inventory.domain.port.in.InventoryUseCase;
import com.mercadolibre.distributed_inventory.domain.port.in.ReservationUseCase;
import com.mercadolibre.distributed_inventory.domain.port.out.CategoryRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.ProductRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.StoreRepositoryPort;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ReservationServiceIntegrationTest {

    @Autowired
    private ReservationUseCase reservationService;

    @Autowired
    private InventoryUseCase inventoryService;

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
        
        inventoryService.restock(storeId, productId, 100, "system", "INITIAL");
        
        entityManager.flush();
    }

    @Test
    void shouldCompleteFullReservationLifecycle() {
        String orderRef = "ORDER-001-" + UUID.randomUUID();
        int quantity = 20;
        
        InventoryItem afterReservation = reservationService.reserveStock(
                storeId, productId, quantity, orderRef
        );
        
        Assertions.assertThat(afterReservation.getAvailable()).isEqualTo(80);
        Assertions.assertThat(afterReservation.getReserved()).isEqualTo(20);
        Assertions.assertThat(afterReservation.getOnHand()).isEqualTo(100);
        
        InventoryItem afterSale = reservationService.confirmSale(
                storeId, productId, quantity, orderRef
        );
        
        Assertions.assertThat(afterSale.getAvailable()).isEqualTo(80);
        Assertions.assertThat(afterSale.getReserved()).isEqualTo(0);
        Assertions.assertThat(afterSale.getCommitted()).isEqualTo(20);
        Assertions.assertThat(afterSale.getOnHand()).isEqualTo(80);
        Assertions.assertThat(afterSale.isConsistent()).isFalse();
    }

    @Test
    void shouldReleaseReservationCorrectly() {
        String orderRef = "ORDER-002-" + UUID.randomUUID();
        int quantity = 15;
        reservationService.reserveStock(storeId, productId, quantity, orderRef);
        
        InventoryItem afterRelease = reservationService.releaseStock(
                storeId, productId, quantity, orderRef
        );
        
        Assertions.assertThat(afterRelease.getAvailable()).isEqualTo(100);
        Assertions.assertThat(afterRelease.getReserved()).isEqualTo(0);
        Assertions.assertThat(afterRelease.getOnHand()).isEqualTo(100);
        Assertions.assertThat(afterRelease.isConsistent()).isTrue();
    }

    @Test
    void shouldPreventDoubleReservationForSameOrder() {
        String orderRef = "ORDER-003-" + UUID.randomUUID();
        int quantity = 10;
        reservationService.reserveStock(storeId, productId, quantity, orderRef);
        
        Assertions.assertThatThrownBy(() ->
                reservationService.reserveStock(storeId, productId, quantity, orderRef)
        ).isInstanceOf(InvalidReservationException.class)
                .hasMessageContaining("Active reservation already exists");
    }

    @Test
    void shouldPreventReservationWhenInsufficientStock() {
        String orderRef = "ORDER-004-" + UUID.randomUUID();
        int quantity = 150;
        
        Assertions.assertThatThrownBy(() ->
                reservationService.reserveStock(storeId, productId, quantity, orderRef)
        ).isInstanceOf(InsufficientStockException.class);
    }

    @Test
    void shouldHandleMultipleReservationsCorrectly() {
        String orderRef1 = "ORDER-005-" + UUID.randomUUID();
        String orderRef2 = "ORDER-006-" + UUID.randomUUID();
        
        InventoryItem afterFirstReservation = reservationService.reserveStock(
                storeId, productId, 30, orderRef1
        );

        InventoryItem afterSecondReservation = reservationService.reserveStock(
                storeId, productId, 20, orderRef2
        );
        
        Assertions.assertThat(afterSecondReservation.getAvailable()).isEqualTo(50);
        Assertions.assertThat(afterSecondReservation.getReserved()).isEqualTo(50); 
        Assertions.assertThat(afterSecondReservation.getOnHand()).isEqualTo(100);
        Assertions.assertThat(afterSecondReservation.isConsistent()).isTrue();
    }
}
