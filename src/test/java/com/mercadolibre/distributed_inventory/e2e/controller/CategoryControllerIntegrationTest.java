package com.mercadolibre.distributed_inventory.e2e.controller;

import com.mercadolibre.distributed_inventory.config.BaseIntegrationTest;
import com.mercadolibre.distributed_inventory.domain.model.Category;
import com.mercadolibre.distributed_inventory.domain.model.Role;
import com.mercadolibre.distributed_inventory.domain.model.User;
import com.mercadolibre.distributed_inventory.domain.port.out.CategoryRepositoryPort;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.CategoryRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.ApiResponse;
import com.mercadolibre.distributed_inventory.infraestructure.security.JwtTokenService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.util.Objects;
import java.util.UUID;

class CategoryControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private CategoryRepositoryPort categoryRepository;

    @Autowired
    private JwtTokenService jwtTokenService;

    private String adminToken;

    @BeforeEach
    void setUp() {
        User adminUser = User.builder()
                .id(UUID.randomUUID())
                .username("admin")
                .email("admin@test.com")
                .role(Role.builder().name(Role.RoleName.ADMIN).build())
                .build();
        adminToken = jwtTokenService.generateToken(adminUser);
    }

    @Test
    void shouldCreateCategorySuccessfully() {
        CategoryRequestDTO request = new CategoryRequestDTO();
        request.setName("Electronics Videogames");
        request.setDescription("Electronic devices");

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        HttpEntity<CategoryRequestDTO> entity = new HttpEntity<>(request, headers);
        
        ResponseEntity<ApiResponse> response = restTemplate.postForEntity(
                "/api/categories", entity, ApiResponse.class
        );
        
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertThat(Objects.requireNonNull(response.getBody()).isSuccess()).isTrue();
    }

    @Test
    void shouldReturnValidationErrorForInvalidRequest() {
        CategoryRequestDTO request = new CategoryRequestDTO();
        request.setName("");

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        HttpEntity<CategoryRequestDTO> entity = new HttpEntity<>(request, headers);
        
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/categories", entity, String.class
        );
        
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldGetCategoriesWithPagination() {
        categoryRepository.save(Category.builder().name("Electronics").description("Devices").build());
        categoryRepository.save(Category.builder().name("Books").description("Literature").build());

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        
        ResponseEntity<ApiResponse> response = restTemplate.exchange(
                "/api/categories?page=0&size=10", HttpMethod.GET, entity, ApiResponse.class
        );
        
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(Objects.requireNonNull(response.getBody()).isSuccess()).isTrue();
    }

    @Test
    void shouldReturn401ForUnauthenticatedRequest() {
        CategoryRequestDTO request = new CategoryRequestDTO();
        request.setName("Test");
        
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/categories", request, String.class
        );
        
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}
