package com.mercadolibre.distributed_inventory.integration.repository;

import com.mercadolibre.distributed_inventory.domain.model.InventoryItem;
import com.mercadolibre.distributed_inventory.domain.model.InventoryTransaction;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.InventoryPersistenceMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.ReservationMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.InventoryItemEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.InventoryItemRepository;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.InventoryTransactionRepository;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.ReservationRepository;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.adapter.InventoryRepositoryAdapter;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class InventoryRepositoryIntegrationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private InventoryItemRepository inventoryJpaRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private InventoryTransactionRepository transactionJpaRepository;

    private InventoryRepositoryAdapter inventoryRepository;
    private InventoryPersistenceMapper mapper;
    private ReservationMapper reservationMapper;

    @BeforeEach
    void setUp() {
        mapper = new InventoryPersistenceMapper();
        inventoryRepository = new InventoryRepositoryAdapter(
                inventoryJpaRepository,reservationRepository, transactionJpaRepository, mapper,reservationMapper
        );
    }

    @Test
    void shouldSaveInventoryItemWithLock() {
        UUID productId = UUID.randomUUID();
        UUID storeId = UUID.randomUUID();
        InventoryItem item = InventoryItem.builder()
                .productId(productId)
                .storeId(storeId)
                .onHand(100)
                .available(80)
                .reserved(20)
                .committed(0)
                .version(1L)
                .build();
        
        InventoryItem saved = inventoryRepository.saveWithLock(item);
        
        Assertions.assertThat(saved.getId()).isNotNull();
        Assertions.assertThat(saved.getProductId()).isEqualTo(productId);
        Assertions.assertThat(saved.getVersion()).isEqualTo(1L);
    }

    @Test
    void shouldFindByProductAndStoreWithLock() {
        UUID productId = UUID.randomUUID();
        UUID storeId = UUID.randomUUID();

        InventoryItemEntity entity = InventoryItemEntity.builder()
                .productId(productId)
                .storeId(storeId)
                .onHand(50)
                .available(30)
                .inTransit(0)
                .reserved(20)
                .committed(0)
                .version(1L)
                .build();
        entityManager.persistAndFlush(entity);
        
        Optional<InventoryItem> found = inventoryRepository
                .findByProductIdAndStoreId(productId, storeId);
        
        Assertions.assertThat(found).isPresent();
        Assertions.assertThat(found.get().getOnHand()).isEqualTo(50);
        Assertions.assertThat(found.get().getAvailable()).isEqualTo(30);
    }
}
