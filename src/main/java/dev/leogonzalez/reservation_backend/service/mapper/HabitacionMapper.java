package dev.leogonzalez.reservation_backend.service.mapper;

import dev.leogonzalez.reservation_backend.dto.HabitacionDto;
import dev.leogonzalez.reservation_backend.model.entity.Habitacion;

public final class HabitacionMapper {
    private HabitacionMapper() {
    }

    public static HabitacionDto toDto(Habitacion h) {
        if (h == null) {
            return null;
        }
        return new HabitacionDto(
                h.getId(),
                h.getNroHabitacion(),
                h.getTipoHabitacion() == null ? null : h.getTipoHabitacion().getId(),
                TipoHabitacionMapper.toDto(h.getTipoHabitacion()),
                h.getEstadoHabitacion());
    }
}

