package dev.leogonzalez.reservation_backend.dto;

import dev.leogonzalez.reservation_backend.model.enums.RolUsuario;

public record LoginResponse(String token, String username, RolUsuario rol) {
}

