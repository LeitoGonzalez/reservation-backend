package dev.leogonzalez.reservation_backend.dto.update;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UpdateClienteRequest(
        @NotBlank String dniCliente,
        @NotBlank String nombreCliente,
        @NotBlank @Email String emailCliente,
        @NotBlank String telefonoCliente) {
}

