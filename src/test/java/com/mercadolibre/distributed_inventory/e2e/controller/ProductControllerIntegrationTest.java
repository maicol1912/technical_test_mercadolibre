package com.mercadolibre.distributed_inventory.e2e.controller;

import com.mercadolibre.distributed_inventory.config.BaseIntegrationTest;
import com.mercadolibre.distributed_inventory.domain.model.Category;
import com.mercadolibre.distributed_inventory.domain.model.Role;
import com.mercadolibre.distributed_inventory.domain.model.User;
import com.mercadolibre.distributed_inventory.domain.port.out.CategoryRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.ProductRepositoryPort;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.ProductRequestDTO;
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

class ProductControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private CategoryRepositoryPort categoryRepository;

    @Autowired
    private ProductRepositoryPort productRepository;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String adminToken;
    private UUID categoryId;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM products");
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
        categoryId = category.getId();
    }

    @Test
    void shouldCreateProductSuccessfully() {
        ProductRequestDTO request = new ProductRequestDTO();
        request.setSku("TEST-001");
        request.setName("Test Product");
        request.setDescription("Test Description");
        request.setCategoryId(categoryId);
        request.setPrice(99.99);

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        HttpEntity<ProductRequestDTO> entity = new HttpEntity<>(request, headers);

        ResponseEntity<ApiResponse> response = restTemplate.postForEntity(
                "/api/products", entity, ApiResponse.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertThat(Objects.requireNonNull(response.getBody()).isSuccess()).isTrue();
    }

    @Test
    void shouldReturnValidationErrorForInvalidProduct() {
        ProductRequestDTO request = new ProductRequestDTO();
        request.setSku("");
        request.setPrice(-10.0);

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        HttpEntity<ProductRequestDTO> entity = new HttpEntity<>(request, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/products", entity, String.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldGetProductsWithPagination() {
        productRepository.save(
                com.mercadolibre.distributed_inventory.domain.model.Product.builder()
                        .sku("PROD-001")
                        .name("Product 1")
                        .description("Description 1")
                        .price(50.0)
                        .build(),
                categoryId
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<ApiResponse> response = restTemplate.exchange(
                "/api/products?page=0&size=10", HttpMethod.GET, entity, ApiResponse.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(Objects.requireNonNull(response.getBody()).isSuccess()).isTrue();
    }

    @Test
    void shouldReturn401ForUnauthenticatedRequest() {
        ProductRequestDTO request = new ProductRequestDTO();
        request.setName("Test Product");

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/products", request, String.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}
