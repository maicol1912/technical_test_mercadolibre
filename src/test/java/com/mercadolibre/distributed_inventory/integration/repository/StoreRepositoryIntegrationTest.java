package com.mercadolibre.distributed_inventory.integration.repository;

import com.mercadolibre.distributed_inventory.domain.model.Store;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.StoreMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.StoreEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.StoreRepository;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.adapter.StoreRepositoryAdapter;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import java.util.Optional;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class StoreRepositoryIntegrationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private StoreRepository storeJpaRepository;

    private StoreRepositoryAdapter storeRepository;
    private StoreMapper storeMapper;

    @BeforeEach
    void setUp() {
        storeMapper = new StoreMapper();
        storeRepository = new StoreRepositoryAdapter(storeJpaRepository, storeMapper);
    }

    @Test
    void shouldSaveAndFindStore() {
        Store store = Store.builder()
                .code("ST-001")
                .name("Main Store")
                .address("123 Main Street")
                .build();

        Store saved = storeRepository.save(store);
        Optional<Store> found = storeRepository.findById(saved.getId());

        Assertions.assertThat(found).isPresent();
        Assertions.assertThat(found.get().getCode()).isEqualTo("ST-001");
        Assertions.assertThat(found.get().getName()).isEqualTo("Main Store");
        Assertions.assertThat(found.get().getAddress()).isEqualTo("123 Main Street");
    }

    @Test
    void shouldFindByCode() {
        StoreEntity entity = StoreEntity.builder()
                .code("ST-002")
                .name("Branch Store")
                .address("456 Branch Ave")
                .build();
        entityManager.persistAndFlush(entity);

        Optional<Store> found = storeRepository.findByCode("ST-002");

        Assertions.assertThat(found).isPresent();
        Assertions.assertThat(found.get().getName()).isEqualTo("Branch Store");
    }

    @Test
    void shouldReturnEmptyWhenCodeNotFound() {
        Optional<Store> found = storeRepository.findByCode("NON-EXISTENT");

        Assertions.assertThat(found).isEmpty();
    }

    @Test
    void shouldDeleteStore() {
        Store store = Store.builder()
                .code("ST-DELETE")
                .name("Store to Delete")
                .address("Delete Street")
                .build();
        Store saved = storeRepository.save(store);

        storeRepository.delete(saved.getId());

        Optional<Store> found = storeRepository.findById(saved.getId());
        Assertions.assertThat(found).isEmpty();
    }
}
