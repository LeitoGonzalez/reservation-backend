package dev.leogonzalez.reservation_backend.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import dev.leogonzalez.reservation_backend.model.enums.EstadoReserva;

public record ReservaCalendarioItemDto(
        UUID nroReserva,
        LocalDateTime fechaHoraEntrada,
        LocalDateTime fechaHoraSalida,
        EstadoReserva estadoReserva,
        String clienteNombre,
        String clienteDni) {
}

