package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.web;

import com.mercadolibre.distributed_inventory.domain.model.User;
import com.mercadolibre.distributed_inventory.domain.port.in.UserUseCase;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.*;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.*;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.UserMapper;
import com.mercadolibre.distributed_inventory.infraestructure.security.StoreAccessValidator;
import com.mercadolibre.distributed_inventory.shared.utils.PublicEndpoint;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "Gestión de usuarios del sistema")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserUseCase userUseCase;
    private final UserMapper userMapper;
    private final StoreAccessValidator storeAccessValidator;


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Crear nuevo usuario",
            description = "Crea un nuevo usuario en el sistema. Solo administradores pueden crear usuarios. " +
                    "Los empleados deben asignarse a una tienda específica."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Usuario creado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Username o email ya existen"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Solo administradores pueden crear usuarios")
    })
    public ApiResponse<UserResponseDTO> createUser(@Valid @RequestBody CreateUserRequestDTO request) {
        User user = userUseCase.createUser(
                request.getUsername(),
                request.getEmail(),
                request.getPassword(),
                request.getRole(),
                request.getStoreId()
        );

        return ApiResponse.success("User created successfully",
                userMapper.domainToResponse(user));
    }

    @GetMapping("/profile")
    @Operation(
            summary = "Obtener perfil personal",
            description = "Obtiene la información del perfil del usuario autenticado actualmente."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Perfil obtenido exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token JWT requerido")
    })
    public ApiResponse<UserProfileResponseDTO> getCurrentUserProfile() {
        var currentUser = storeAccessValidator.getCurrentUser();

        log.info("Getting profile for user: {}", currentUser.getUsername());

        User user = userUseCase.getUserById(currentUser.getUserId());

        return ApiResponse.success("Profile retrieved successfully",
                userMapper.domainToProfileResponse(user));
    }

    @PutMapping("/profile")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Operation(
            summary = "Actualizar perfil personal",
            description = "Permite al usuario actualizar su propia información de perfil como email."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Perfil actualizado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Email ya existe")
    })
    public ApiResponse<UserResponseDTO> updateCurrentUserProfile(
            @Valid @RequestBody UpdateUserRequestDTO request) {

        var currentUser = storeAccessValidator.getCurrentUser();

        log.info("Updating profile for user: {}", currentUser.getUsername());

        User updatedUser = userUseCase.updateUserProfile(currentUser.getUserId(), request);

        return ApiResponse.success("Profile updated successfully",
                userMapper.domainToResponse(updatedUser));
    }

    @PutMapping("/change-password")
    @PreAuthorize("hasAnyRole('ADMIN', 'EMPLOYEE')")
    @Operation(
            summary = "Cambiar contraseña",
            description = "Permite al usuario cambiar su contraseña actual. " +
                    "Se requiere la contraseña actual para confirmar la identidad."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Contraseña cambiada exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Contraseña actual incorrecta"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token JWT requerido")
    })
    public ApiResponse<Void> changePassword(@Valid @RequestBody ChangePasswordRequestDTO request) {
        var currentUser = storeAccessValidator.getCurrentUser();

        log.info("Changing password for user: {}", currentUser.getUsername());

        userUseCase.changePassword(
                currentUser.getUserId(), request.getCurrentPassword(), request.getNewPassword());

        return ApiResponse.success("Password changed successfully", null);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Obtener usuario por ID",
            description = "Obtiene información completa de un usuario específico. " +
                    "Solo disponible para administradores."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuario encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Solo administradores")
    })
    public ApiResponse<UserResponseDTO> getUserById(@PathVariable UUID id) {

        log.info("Getting user: {} by admin: {}", id,
                storeAccessValidator.getCurrentUser().getUsername());

        User user = userUseCase.getUserById(id);

        return ApiResponse.success("User retrieved successfully",
                userMapper.domainToResponse(user));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Actualizar usuario",
            description = "Permite a un administrador actualizar la información de un usuario específico."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuario actualizado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ApiResponse<UserResponseDTO> updateUser(@PathVariable UUID id,
                                                   @Valid @RequestBody UpdateUserRequestDTO request) {

        log.info("Updating user: {} by admin: {}", id,
                storeAccessValidator.getCurrentUser().getUsername());

        User updatedUser = userUseCase.updateUser(id, request);

        return ApiResponse.success("User updated successfully",
                userMapper.domainToResponse(updatedUser));
    }

    @PutMapping("/{id}/assign-store")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Asignar usuario a una tienda",
            description = "Permite a un administrador asignar un usuario a una tienda específica."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuario asignado a tienda exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Usuario o tienda no encontrados")
    })
    public ApiResponse<UserResponseDTO> assignUserToStore(@PathVariable UUID id,
                                                          @Valid @RequestBody AssignStoreRequestDTO request) {

        log.info("Assigning user: {} to store: {} by admin: {}", id, request.getStoreId(),
                storeAccessValidator.getCurrentUser().getUsername());

        User updatedUser = userUseCase.assignUserToStore(id, request.getStoreId());

        return ApiResponse.success("User assigned to store successfully",
                userMapper.domainToResponse(updatedUser));
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Activar usuario",
            description = "Permite a un administrador activar un usuario previamente desactivado."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuario activado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ApiResponse<UserResponseDTO> activateUser(@PathVariable UUID id) {

        log.info("Activating user: {} by admin: {}", id,
                storeAccessValidator.getCurrentUser().getUsername());

        User activatedUser = userUseCase.activateUser(id);

        return ApiResponse.success("User activated successfully",
                userMapper.domainToResponse(activatedUser));
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Desactivar usuario",
            description = "Permite a un administrador desactivar un usuario."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuario desactivado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ApiResponse<UserResponseDTO> deactivateUser(@PathVariable UUID id) {

        log.info("Deactivating user: {} by admin: {}", id,
                storeAccessValidator.getCurrentUser().getUsername());

        User deactivatedUser = userUseCase.deactivateUser(id);

        return ApiResponse.success("User deactivated successfully",
                userMapper.domainToResponse(deactivatedUser));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Eliminar usuario",
            description = "Permite a un administrador eliminar un usuario del sistema."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuario eliminado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Usuario no encontrado")
    })
    public ApiResponse<Void> deleteUser(@PathVariable UUID id) {

        log.info("Deleting user: {} by admin: {}", id,
                storeAccessValidator.getCurrentUser().getUsername());

        userUseCase.deleteUser(id);

        return ApiResponse.success("User deleted successfully", null);
    }

    @GetMapping("/store/{storeId}")
    @PreAuthorize("hasRole('ADMIN') or (hasRole('EMPLOYEE') and @storeAccessValidator.getCurrentUserStoreId() == #storeId)")
    @Operation(
            summary = "Obtener usuarios de una tienda",
            description = "Devuelve todos los usuarios asignados a una tienda específica. " +
                    "Solo accesible por administradores o empleados de esa tienda."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuarios de la tienda obtenidos exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Acceso denegado")
    })
    public ApiResponse<List<UserResponseDTO>> getUsersByStore(@PathVariable UUID storeId) {

        log.info("Getting users for store: {} by user: {}", storeId,
                storeAccessValidator.getCurrentUser().getUsername());

        List<User> users = userUseCase.findUsersByStore(storeId);
        List<UserResponseDTO> response = users.stream()
                .map(userMapper::domainToResponse)
                .toList();

        return ApiResponse.successList("Store users retrieved successfully", response);
    }

    @GetMapping("/employees")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Obtener todos los empleados",
            description = "Devuelve una lista de todos los usuarios con rol EMPLOYEE."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Empleados obtenidos exitosamente")
    })
    public ApiResponse<List<UserResponseDTO>> getAllEmployees() {

        log.info("Getting all employees by admin: {}",
                storeAccessValidator.getCurrentUser().getUsername());

        List<User> employees = userUseCase.findAllEmployees();
        List<UserResponseDTO> response = employees.stream()
                .map(userMapper::domainToResponse)
                .toList();

        return ApiResponse.successList("Employees retrieved successfully", response);
    }

    @GetMapping("/admins")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
            summary = "Obtener todos los administradores",
            description = "Devuelve una lista de todos los usuarios con rol ADMIN."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Administradores obtenidos exitosamente")
    })
    public ApiResponse<List<UserResponseDTO>> getAllAdmins() {

        log.info("Getting all admins by admin: {}",
                storeAccessValidator.getCurrentUser().getUsername());

        List<User> admins = userUseCase.findAllAdmins();
        List<UserResponseDTO> response = admins.stream()
                .map(userMapper::domainToResponse)
                .toList();

        return ApiResponse.successList("Admins retrieved successfully", response);
    }
}