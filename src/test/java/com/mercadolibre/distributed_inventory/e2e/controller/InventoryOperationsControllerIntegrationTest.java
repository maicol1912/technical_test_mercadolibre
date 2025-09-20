package com.mercadolibre.distributed_inventory.e2e.controller;

import com.mercadolibre.distributed_inventory.config.BaseIntegrationTest;
import com.mercadolibre.distributed_inventory.domain.model.*;
import com.mercadolibre.distributed_inventory.domain.port.out.CategoryRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.InventoryRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.ProductRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.StoreRepositoryPort;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.AdjustStockRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.RestockRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.ApiResponse;
import com.mercadolibre.distributed_inventory.infraestructure.security.JwtTokenService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.UUID;

class InventoryOperationsControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private InventoryRepositoryPort inventoryRepository;

    @Autowired
    private ProductRepositoryPort productRepository;

    @Autowired
    private StoreRepositoryPort storeRepository;

    @Autowired
    private CategoryRepositoryPort categoryRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String adminToken;
    private UUID storeId;
    private UUID productId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM inventory_transactions");
        jdbcTemplate.execute("DELETE FROM inventory_items");
        jdbcTemplate.execute("DELETE FROM products");
        jdbcTemplate.execute("DELETE FROM stores");
        jdbcTemplate.execute("DELETE FROM categories");
        
        User adminUser = User.builder()
                .id(UUID.randomUUID())
                .username("admin")
                .email("admin@test.com")
                .role(Role.builder().name(Role.RoleName.ADMIN).build())
                .build();
        adminToken = jwtTokenService.generateToken(adminUser);
        
        Category category = categoryRepository.save(
                Category.builder()
                        .name("Electronics-" + UUID.randomUUID())
                        .description("Devices")
                        .build()
        );

        Store store = storeRepository.save(
                Store.builder()
                        .code("ST-" + UUID.randomUUID())
                        .name("Main Store")
                        .address("123 Main St")
                        .build()
        );
        storeId = store.getId();

        Product product = productRepository.save(
                Product.builder()
                        .sku("SKU-" + UUID.randomUUID())
                        .name("Test Product")
                        .description("Test Description")
                        .price(99.99)
                        .build(),
                category.getId()
        );
        productId = product.getId();
    }

    @Test
    void shouldAdjustStockSuccessfully() {
        AdjustStockRequestDTO request = new AdjustStockRequestDTO();
        request.setStoreId(storeId);
        request.setProductId(productId);
        request.setQuantity(50);
        request.setActor("admin");
        request.setReferenceId("ADJ-" + UUID.randomUUID());

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        HttpEntity<AdjustStockRequestDTO> entity = new HttpEntity<>(request, headers);
        
        ResponseEntity<ApiResponse> response = restTemplate.postForEntity(
                "/api/v1/inventory-operations/adjust-stock", entity, ApiResponse.class
        );
        
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody()).isNotNull();
        Assertions.assertThat(response.getBody().isSuccess()).isTrue();
    }

    @Test
    void shouldRestockSuccessfully() {
        RestockRequestDTO request = new RestockRequestDTO();
        request.setStoreId(storeId);
        request.setProductId(productId);
        request.setQuantity(100);
        request.setActor("supplier");
        request.setReferenceId("PO-" + UUID.randomUUID());

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        HttpEntity<RestockRequestDTO> entity = new HttpEntity<>(request, headers);
        
        ResponseEntity<ApiResponse> response = restTemplate.postForEntity(
                "/api/v1/inventory-operations/restock", entity, ApiResponse.class
        );
        
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody()).isNotNull();
        Assertions.assertThat(response.getBody().isSuccess()).isTrue();
    }
}
