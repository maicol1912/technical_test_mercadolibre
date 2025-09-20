package com.mercadolibre.distributed_inventory.e2e.controller;

import com.mercadolibre.distributed_inventory.config.BaseIntegrationTest;
import com.mercadolibre.distributed_inventory.config.IntegrationTest;
import com.mercadolibre.distributed_inventory.domain.model.Role;
import com.mercadolibre.distributed_inventory.domain.model.User;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.CreateUserRequestDTO;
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

class UserControllerIntegrationTest extends BaseIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private String adminToken;

    @BeforeEach
    void setUp() {
        jdbcTemplate.execute("DELETE FROM users WHERE username NOT IN ('admin','employee')");

        User adminUser = User.builder()
                .id(UUID.randomUUID())
                .username("admin")
                .email("admin@test.com")
                .role(Role.builder().name(Role.RoleName.ADMIN).build())
                .build();
        adminToken = jwtTokenService.generateToken(adminUser);
    }

    @Test
    void shouldCreateUserSuccessfully() {
        CreateUserRequestDTO request = new CreateUserRequestDTO();
        request.setUsername("testuser");
        request.setEmail("testuser@example.com");
        request.setPassword("password123");
        request.setRole(Role.RoleName.EMPLOYEE);
        request.setStoreId(UUID.randomUUID());

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        HttpEntity<CreateUserRequestDTO> entity = new HttpEntity<>(request, headers);

        ResponseEntity<ApiResponse> response = restTemplate.postForEntity(
                "/api/v1/users", entity, ApiResponse.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertThat(Objects.requireNonNull(response.getBody()).isSuccess()).isTrue();
    }

    @Test
    void shouldReturnValidationErrorForInvalidUser() {
        CreateUserRequestDTO request = new CreateUserRequestDTO();
        request.setUsername("");
        request.setEmail("invalid-email");

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        HttpEntity<CreateUserRequestDTO> entity = new HttpEntity<>(request, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/v1/users", entity, String.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void shouldGetCurrentUserProfile() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(adminToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        ResponseEntity<ApiResponse> response = restTemplate.exchange(
                "/api/v1/users/profile", HttpMethod.GET, entity, ApiResponse.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(Objects.requireNonNull(response.getBody()).isSuccess()).isTrue();
    }

    @Test
    void shouldReturn403ForNonAdminCreatingUser() {
        User employeeUser = User.builder()
                .id(UUID.randomUUID())
                .username("employee")
                .email("employee@test.com")
                .role(Role.builder().name(Role.RoleName.EMPLOYEE).build())
                .storeId(UUID.randomUUID())
                .build();
        String employeeToken = jwtTokenService.generateToken(employeeUser);

        CreateUserRequestDTO request = new CreateUserRequestDTO();
        request.setUsername("newuser");
        request.setEmail("new@example.com");
        request.setPassword("password123");
        request.setRole(Role.RoleName.EMPLOYEE);

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(employeeToken);
        HttpEntity<CreateUserRequestDTO> entity = new HttpEntity<>(request, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/v1/users", entity, String.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }
}
