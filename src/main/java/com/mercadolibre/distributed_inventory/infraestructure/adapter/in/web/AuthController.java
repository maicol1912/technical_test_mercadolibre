package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.web;

import com.mercadolibre.distributed_inventory.domain.port.in.AuthenticationUseCase;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.LoginRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.RefreshTokenRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.ApiResponse;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.LoginResponseDTO;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Autenticación JWT")
public class AuthController {

    private final AuthenticationUseCase authenticationUseCase;

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequest) {
        log.info("Login attempt for user: {}", loginRequest.getUsername());

        LoginResponseDTO response = authenticationUseCase.login(loginRequest);

        log.info("User {} logged in successfully", loginRequest.getUsername());
        return ApiResponse.success("Login successful", response);
    }

    @PostMapping("/refresh")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<LoginResponseDTO> refreshToken(@Valid @RequestBody RefreshTokenRequestDTO refreshRequest) {
        log.info("Token refresh requested");

        LoginResponseDTO response = authenticationUseCase.refreshToken(refreshRequest.getRefreshToken());

        return ApiResponse.success("Token refreshed successfully", response);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Void> logout() {
        log.info("User logged out");
        return ApiResponse.success("Logout successful", null);
    }
}

