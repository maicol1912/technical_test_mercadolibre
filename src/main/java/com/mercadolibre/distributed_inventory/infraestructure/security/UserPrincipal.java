package com.mercadolibre.distributed_inventory.infraestructure.security;

import com.mercadolibre.distributed_inventory.domain.model.User;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.UUID;

@RequiredArgsConstructor
@Builder
@Data
public class UserPrincipal implements UserDetails {

    private final User user;

    public UUID getUserId() {
        return user.getId();
    }

    public UUID getStoreId() {
        return user.getStoreId();
    }

    public String getEmail() {
        return user.getEmail();
    }

    public boolean canAccessStore(UUID storeId) {
        return user.canAccessStore(storeId);
    }

    public boolean isAdmin() {
        return user.isAdmin();
    }

    public boolean isEmployee() {
        return user.isEmployee();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (user.getRole() == null) {
            return Collections.emptyList(); // O lanza una excepción si el rol es obligatorio
        }
        GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + user.getRole().getName().name());
        return Collections.singletonList(authority);
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return user.isActive();
    }
}
