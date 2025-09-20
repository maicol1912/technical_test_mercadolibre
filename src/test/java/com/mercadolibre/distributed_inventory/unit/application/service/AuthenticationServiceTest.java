package com.mercadolibre.distributed_inventory.unit.application.service;

import com.mercadolibre.distributed_inventory.application.service.AuthenticationService;
import com.mercadolibre.distributed_inventory.domain.exception.InvalidCredentialsException;
import com.mercadolibre.distributed_inventory.domain.model.Role;
import com.mercadolibre.distributed_inventory.domain.model.User;
import com.mercadolibre.distributed_inventory.domain.port.out.UserRepositoryPort;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.LoginRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.LoginResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.security.JwtTokenService;
import com.mercadolibre.distributed_inventory.infraestructure.security.UserPrincipal;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenService jwtTokenService;

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthenticationService authenticationService;

    @Test
    void shouldLoginSuccessfully() {
        LoginRequestDTO loginRequest = new LoginRequestDTO();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("password123");

        Role role = Role.builder()
                .name(Role.RoleName.ADMIN)
                .build();

        User user = User.builder()
                .id(UUID.randomUUID())
                .username("testuser")
                .email("test@example.com")
                .role(role)
                .storeId(UUID.randomUUID())
                .build();

        UserPrincipal userPrincipal = new UserPrincipal(user);

        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken("testuser", "password123");

        Mockito.when(authenticationManager.authenticate(Mockito.any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        Mockito.when(authentication.getPrincipal()).thenReturn(userPrincipal);
        Mockito.when(userRepositoryPort.findByUsername("testuser")).thenReturn(Optional.of(user));
        Mockito.when(jwtTokenService.generateToken(user)).thenReturn("access-token");
        Mockito.when(jwtTokenService.generateRefreshToken(user)).thenReturn("refresh-token");
        Mockito.when(userRepositoryPort.save(Mockito.any(User.class))).thenReturn(user);

        LoginResponseDTO response = authenticationService.login(loginRequest);

        Assertions.assertThat(response.getAccessToken()).isEqualTo("access-token");
        Assertions.assertThat(response.getRefreshToken()).isEqualTo("refresh-token");
        Assertions.assertThat(response.getUsername()).isEqualTo("testuser");
        Assertions.assertThat(response.getTokenType()).isEqualTo("Bearer");

        Mockito.verify(userRepositoryPort).save(Mockito.argThat(savedUser ->
                savedUser.getLastLoginAt() != null));
    }

    @Test
    void shouldThrowExceptionWhenAuthenticationFails() {
        LoginRequestDTO loginRequest = new LoginRequestDTO();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("wrongpassword");

        Mockito.when(authenticationManager.authenticate(Mockito.any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        Assertions.assertThatThrownBy(() -> authenticationService.login(loginRequest))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessageContaining("INVALID_CREDENTIALS");
    }

    @Test
    void shouldRefreshTokenSuccessfully() {
        String refreshToken = "valid-refresh-token";
        String username = "testuser";

        Role role = Role.builder()
                .name(Role.RoleName.ADMIN)
                .build();

        User user = User.builder()
                .id(UUID.randomUUID())
                .username(username)
                .email("test@example.com")
                .role(role)
                .build();

        Mockito.when(jwtTokenService.validateToken(refreshToken)).thenReturn(true);
        Mockito.when(jwtTokenService.getUsernameFromToken(refreshToken)).thenReturn(username);
        Mockito.when(userRepositoryPort.findByUsername(username)).thenReturn(Optional.of(user));
        Mockito.when(jwtTokenService.generateToken(user)).thenReturn("new-access-token");
        Mockito.when(jwtTokenService.generateRefreshToken(user)).thenReturn("new-refresh-token");

        LoginResponseDTO response = authenticationService.refreshToken(refreshToken);

        Assertions.assertThat(response.getAccessToken()).isEqualTo("new-access-token");
        Assertions.assertThat(response.getRefreshToken()).isEqualTo("new-refresh-token");
        Assertions.assertThat(response.getUsername()).isEqualTo(username);
    }

    @Test
    void shouldThrowExceptionWhenRefreshTokenIsInvalid() {
        String invalidToken = "invalid-refresh-token";

        Mockito.when(jwtTokenService.validateToken(invalidToken)).thenReturn(false);

        Assertions.assertThatThrownBy(() -> authenticationService.refreshToken(invalidToken))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessageContaining("INVALID_CREDENTIALS");
    }

    @Test
    void shouldThrowExceptionWhenUserNotFoundDuringRefresh() {
        String refreshToken = "valid-refresh-token";
        String username = "nonexistentuser";

        Mockito.when(jwtTokenService.validateToken(refreshToken)).thenReturn(true);
        Mockito.when(jwtTokenService.getUsernameFromToken(refreshToken)).thenReturn(username);
        Mockito.when(userRepositoryPort.findByUsername(username)).thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() -> authenticationService.refreshToken(refreshToken))
                .isInstanceOf(InvalidCredentialsException.class)
                .hasMessageContaining("INVALID_CREDENTIALS");
    }
}
