package dev.leogonzalez.reservation_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import dev.leogonzalez.reservation_backend.model.enums.EstadoReserva;

/** Output DTO for reservation details. */
public record ReservaResponseDto(
        UUID nroReserva,
        LocalDateTime fechaReserva,
        ClienteDto cliente,
        HabitacionDto habitacion,
        LocalDateTime fechaHoraEntrada,
        LocalDateTime fechaHoraSalida,
        BigDecimal precioTotal,
        EstadoReserva estadoReserva) {
}

