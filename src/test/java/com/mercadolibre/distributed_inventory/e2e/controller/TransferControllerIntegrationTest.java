package com.mercadolibre.distributed_inventory.e2e.controller;

import com.mercadolibre.distributed_inventory.config.BaseIntegrationTest;
import com.mercadolibre.distributed_inventory.domain.model.*;
import com.mercadolibre.distributed_inventory.domain.port.out.*;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.CreateTransferRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.ApiResponse;
import com.mercadolibre.distributed_inventory.infraestructure.security.JwtTokenService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Objects;
import java.util.UUID;

class TransferControllerIntegrationTest extends BaseIntegrationTest {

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
    private UUID fromStoreId;
    private UUID toStoreId;
    private UUID productId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM transfers");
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
                        .description("Electronic devices")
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
                        .description("Test Description")
                        .price(99.99)
                        .build(),
                category.getId()
        );
        productId = product.getId();

        InventoryItem inventory = InventoryItem.builder()
                .productId(productId)
                .storeId(fromStoreId)
                .onHand(100)
                .available(100)
                .reserved(0)
                .committed(0)
                .inTransit(0)
                .version(0L)
                .build();
        inventoryRepository.saveWithLock(inventory);
    }

    @Test
    void shouldCreateTransferSuccessfully() {
        CreateTransferRequestDTO request = new CreateTransferRequestDTO();
        request.setFromStoreId(fromStoreId);
        request.setToStoreId(toStoreId);
        request.setProductId(productId);
        request.setQuantity(50);
        request.setRequestedBy("admin");

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        HttpEntity<CreateTransferRequestDTO> entity = new HttpEntity<>(request, headers);

        ResponseEntity<ApiResponse> response = restTemplate.postForEntity(
                "/api/v1/transfers", entity, ApiResponse.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertThat(Objects.requireNonNull(response.getBody()).isSuccess()).isTrue();
    }

    @Test
    void shouldReturnValidationErrorForInvalidTransfer() {
        CreateTransferRequestDTO request = new CreateTransferRequestDTO();
        request.setFromStoreId(fromStoreId);
        request.setToStoreId(fromStoreId); // Same store - invalid
        request.setQuantity(-10); // Negative quantity - invalid

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        HttpEntity<CreateTransferRequestDTO> entity = new HttpEntity<>(request, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/v1/transfers", entity, String.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldGetAllTransfers() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<ApiResponse> response = restTemplate.exchange(
                "/api/v1/transfers", HttpMethod.GET, entity, ApiResponse.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(Objects.requireNonNull(response.getBody()).isSuccess()).isTrue();
    }
}
