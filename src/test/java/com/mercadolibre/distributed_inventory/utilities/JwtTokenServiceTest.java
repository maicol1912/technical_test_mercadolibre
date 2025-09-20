package com.mercadolibre.distributed_inventory.utilities;

import com.mercadolibre.distributed_inventory.domain.model.Role;
import com.mercadolibre.distributed_inventory.domain.model.User;
import com.mercadolibre.distributed_inventory.infraestructure.security.JwtTokenService;
import com.mercadolibre.distributed_inventory.infraestructure.security.UserPrincipal;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.UUID;

class JwtTokenServiceTest {

    private JwtTokenService jwtTokenService;
    private User testUser;

    @BeforeEach
    void setUp() {
        String secret = "bXlTdXBlclNlY3JldEtleUZvckpXVFRoYXRJc1ZlcnlTZWN1cmVBbmRIYXNBdExlYXN0NjRCeXRlc0ZvckVudGVycHJpc2VBcHBsaWNhdGlvbk1lcmNhZG9MaWJyZQ==";
        long jwtExpiration = 3600000;
        long refreshExpiration = 86400000;

        jwtTokenService = new JwtTokenService(secret, jwtExpiration, refreshExpiration);

        Role role = Role.builder()
                .name(Role.RoleName.ADMIN)
                .description("Admin role")
                .build();

        testUser = User.builder()
                .id(UUID.randomUUID())
                .username("testuser")
                .email("test@example.com")
                .role(role)
                .storeId(UUID.randomUUID())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void shouldGenerateValidAccessToken() {
        String token = jwtTokenService.generateToken(testUser);

        Assertions.assertThat(token).isNotNull();
        Assertions.assertThat(token).isNotEmpty();

        String username = jwtTokenService.getUsernameFromToken(token);
        UUID userId = jwtTokenService.getUserIdFromToken(token);
        UUID storeId = jwtTokenService.getStoreIdFromToken(token);

        Assertions.assertThat(username).isEqualTo(testUser.getUsername());
        Assertions.assertThat(userId).isEqualTo(testUser.getId());
        Assertions.assertThat(storeId).isEqualTo(testUser.getStoreId());
    }

    @Test
    void shouldGenerateValidRefreshToken() {
        String refreshToken = jwtTokenService.generateRefreshToken(testUser);

        Assertions.assertThat(refreshToken).isNotNull();
        Assertions.assertThat(refreshToken).isNotEmpty();

        String username = jwtTokenService.getUsernameFromToken(refreshToken);
        Assertions.assertThat(username).isEqualTo(testUser.getUsername());
    }

    @Test
    void shouldValidateValidToken() {
        String token = jwtTokenService.generateToken(testUser);
        UserDetails userDetails = new UserPrincipal(testUser);

        Boolean isValid = jwtTokenService.validateToken(token, userDetails);
        Boolean isValidWithoutUserDetails = jwtTokenService.validateToken(token);

        Assertions.assertThat(isValid).isTrue();
        Assertions.assertThat(isValidWithoutUserDetails).isTrue();
    }

    @Test
    void shouldRejectInvalidToken() {
        String invalidToken = "invalid.jwt.token";

        Boolean isValid = jwtTokenService.validateToken(invalidToken);

        Assertions.assertThat(isValid).isFalse();
    }

    @Test
    void shouldDetectExpiredToken() {
        JwtTokenService shortExpirationService = new JwtTokenService(
                "bXlTdXBlclNlY3JldEtleUZvckpXVFRoYXRJc1ZlcnlTZWN1cmVBbmRIYXNBdExlYXN0NjRCeXRlc0ZvckVudGVycHJpc2VBcHBsaWNhdGlvbk1lcmNhZG9MaWJyZQ==",
                1,
                1000
        );

        String token = shortExpirationService.generateToken(testUser);

        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Boolean isExpired = shortExpirationService.isTokenExpired(token);
        Assertions.assertThat(isExpired).isTrue();
    }
}
