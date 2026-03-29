package dev.leogonzalez.reservation_backend.dto;

import java.util.List;

public record CalendarioHabitacionDto(
        HabitacionDto habitacion,
        List<ReservaCalendarioItemDto> reservas) {
}

