package dev.leogonzalez.reservation_backend.dto;

import dev.leogonzalez.reservation_backend.model.enums.RolUsuario;

public record UsuarioResponseDto(Long id, String username, RolUsuario rol) {
}

