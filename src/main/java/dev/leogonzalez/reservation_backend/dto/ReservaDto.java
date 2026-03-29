package dev.leogonzalez.reservation_backend.dto;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

/** Input DTO for creating a reservation. */
public record ReservaDto(
        @NotNull Long clienteId,
        @NotNull Long habitacionId,
        @NotNull LocalDateTime fechaHoraEntrada,
        @NotNull LocalDateTime fechaHoraSalida) {
}

