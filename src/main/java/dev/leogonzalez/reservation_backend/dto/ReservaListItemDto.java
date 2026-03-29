package dev.leogonzalez.reservation_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import dev.leogonzalez.reservation_backend.model.enums.EstadoReserva;

public record ReservaListItemDto(
        UUID nroReserva,
        String clienteNombre,
        String habitacionNro,
        String tipoHabitacionNombre,
        LocalDateTime fechaHoraEntrada,
        LocalDateTime fechaHoraSalida,
        BigDecimal precioTotal,
        EstadoReserva estadoReserva) {
}

