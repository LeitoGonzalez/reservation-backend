package dev.leogonzalez.reservation_backend.dto;

import dev.leogonzalez.reservation_backend.model.enums.EstadoHabitacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record HabitacionDto(
        Long id,
        @NotBlank String nroHabitacion,
        @NotNull Long tipoHabitacionId,
        TipoHabitacionDto tipoHabitacion,
        @NotNull EstadoHabitacion estadoHabitacion) {
}

