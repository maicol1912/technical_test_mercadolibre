package com.mercadolibre.distributed_inventory.infraestructure.security;

import com.mercadolibre.distributed_inventory.domain.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepositoryPort userRepositoryPort;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Loading user details for username: {}", username);

        return userRepositoryPort.findByUsername(username)
                .map(user -> {
                    log.debug("User found: {}, active: {}, roles: {}",
                            user.getUsername(),
                            user.isActive(),
                            user.getRole());

                    UserPrincipal principal = new UserPrincipal(user);
                    log.debug("UserPrincipal authorities: {}", principal.getAuthorities());
                    return principal;
                })
                .orElseThrow(() -> {
                    log.warn("User not found: {}", username);
                    return new UsernameNotFoundException("User not found: " + username);
                });
    }
}
