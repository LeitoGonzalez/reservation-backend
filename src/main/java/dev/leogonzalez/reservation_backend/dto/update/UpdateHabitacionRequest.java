package dev.leogonzalez.reservation_backend.dto.update;

import dev.leogonzalez.reservation_backend.model.enums.EstadoHabitacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateHabitacionRequest(
        @NotBlank String nroHabitacion,
        @NotNull Long tipoHabitacionId,
        @NotNull EstadoHabitacion estadoHabitacion) {
}

