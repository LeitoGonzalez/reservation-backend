package dev.leogonzalez.reservation_backend.dto;

import dev.leogonzalez.reservation_backend.model.enums.EstadoReserva;
import jakarta.validation.constraints.NotNull;

public record UpdateEstadoReservaRequest(@NotNull EstadoReserva estadoReserva) {
}

