package com.mercadolibre.distributed_inventory.application.service;

import com.mercadolibre.distributed_inventory.domain.exception.InvalidCredentialsException;
import com.mercadolibre.distributed_inventory.domain.model.User;
import com.mercadolibre.distributed_inventory.domain.port.in.AuthenticationUseCase;
import com.mercadolibre.distributed_inventory.domain.port.out.UserRepositoryPort;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.LoginRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.LoginResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.security.JwtTokenService;
import com.mercadolibre.distributed_inventory.infraestructure.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationService implements AuthenticationUseCase {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final UserRepositoryPort userRepositoryPort;

    public LoginResponseDTO login(LoginRequestDTO loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            User user = userRepositoryPort.findByUsername(userPrincipal.getUsername())
                    .orElseThrow(() -> new InvalidCredentialsException("User not found"));

            user.setLastLoginAt(LocalDateTime.now());
            userRepositoryPort.save(user);

            String accessToken = jwtTokenService.generateToken(user);
            String refreshToken = jwtTokenService.generateRefreshToken(user);

            log.info("User {} authenticated successfully", userPrincipal.getUsername());

            return LoginResponseDTO.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .tokenType("Bearer")
                    .expiresIn(3600)
                    .userId(userPrincipal.getUserId())
                    .username(userPrincipal.getUsername())
                    .email(userPrincipal.getEmail())
                    .storeId(userPrincipal.getStoreId())
                    .role(user.getRole().getName().toString())
                    .build();

        } catch (AuthenticationException e) {
            log.warn("Authentication failed for user: {}", loginRequest.getUsername());
            throw new InvalidCredentialsException("Invalid username or password");
        }
    }

    public LoginResponseDTO refreshToken(String refreshToken) {
        try {
            if (!jwtTokenService.validateToken(refreshToken)) {
                throw new InvalidCredentialsException("Invalid refresh token");
            }

            String username = jwtTokenService.getUsernameFromToken(refreshToken);
            User user = userRepositoryPort.findByUsername(username)
                    .orElseThrow(() -> new InvalidCredentialsException("User not found"));

            String newAccessToken = jwtTokenService.generateToken(user);
            String newRefreshToken = jwtTokenService.generateRefreshToken(user);

            return LoginResponseDTO.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .tokenType("Bearer")
                    .expiresIn(3600)
                    .userId(user.getId())
                    .username(user.getUsername())
                    .email(user.getEmail())
                    .storeId(user.getStoreId())
                    .role(user.getRole().toString())
                    .build();

        } catch (Exception e) {
            log.warn("Token refresh failed: {}", e.getMessage());
            throw new InvalidCredentialsException("Invalid refresh token");
        }
    }
}
