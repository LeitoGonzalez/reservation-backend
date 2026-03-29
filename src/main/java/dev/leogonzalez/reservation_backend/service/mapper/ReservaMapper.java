package dev.leogonzalez.reservation_backend.service.mapper;

import dev.leogonzalez.reservation_backend.dto.ReservaListItemDto;
import dev.leogonzalez.reservation_backend.dto.ReservaResponseDto;
import dev.leogonzalez.reservation_backend.model.entity.Reserva;

public final class ReservaMapper {
    private ReservaMapper() {
    }

    public static ReservaResponseDto toResponseDto(Reserva r) {
        if (r == null) {
            return null;
        }
        return new ReservaResponseDto(
                r.getNroReserva(),
                r.getFechaReserva(),
                ClienteMapper.toDto(r.getCliente()),
                HabitacionMapper.toDto(r.getHabitacion()),
                r.getFechaHoraEntrada(),
                r.getFechaHoraSalida(),
                r.getPrecioTotal(),
                r.getEstadoReserva());
    }

    public static ReservaListItemDto toListItemDto(Reserva r) {
        if (r == null) {
            return null;
        }
        String clienteNombre = r.getCliente() == null ? null : r.getCliente().getNombreCliente();
        String habitacionNro = r.getHabitacion() == null ? null : r.getHabitacion().getNroHabitacion();
        String tipoNombre = "";
        if (r.getHabitacion() != null && r.getHabitacion().getTipoHabitacion() != null) {
            tipoNombre = r.getHabitacion().getTipoHabitacion().getNombreTipoH();
        }
        return new ReservaListItemDto(
                r.getNroReserva(),
                clienteNombre,
                habitacionNro,
                tipoNombre,
                r.getFechaHoraEntrada(),
                r.getFechaHoraSalida(),
                r.getPrecioTotal(),
                r.getEstadoReserva());
    }
}

