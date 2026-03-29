package dev.leogonzalez.reservation_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ClienteDto(
        Long id,
        @NotBlank String dniCliente,
        @NotBlank String nombreCliente,
        @NotBlank @Email String emailCliente,
        @NotBlank String telefonoCliente) {
}

