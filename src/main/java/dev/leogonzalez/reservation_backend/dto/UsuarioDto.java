package dev.leogonzalez.reservation_backend.dto;

import dev.leogonzalez.reservation_backend.model.enums.RolUsuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UsuarioDto(
        Long id,
        @NotBlank String username,
        /** Only used on create/update; responses should omit it (see UsuarioResponseDto). */
        String password,
        @NotNull RolUsuario rol) {
}

