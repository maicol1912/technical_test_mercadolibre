package com.mercadolibre.distributed_inventory.domain.port.in;

import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.LoginRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.LoginResponseDTO;

public interface AuthenticationUseCase {
    LoginResponseDTO login(LoginRequestDTO loginRequest);
    LoginResponseDTO refreshToken(String refreshToken);
}
