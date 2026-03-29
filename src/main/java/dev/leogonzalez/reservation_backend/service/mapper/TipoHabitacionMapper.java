package dev.leogonzalez.reservation_backend.service.mapper;

import java.math.BigDecimal;

import dev.leogonzalez.reservation_backend.dto.TipoHabitacionDto;
import dev.leogonzalez.reservation_backend.model.entity.TipoHabitacion;

public final class TipoHabitacionMapper {
    private TipoHabitacionMapper() {
    }

    public static TipoHabitacionDto toDto(TipoHabitacion t) {
        if (t == null) {
            return null;
        }
        return new TipoHabitacionDto(
                t.getId(),
                t.getCodTipoH(),
                t.getNombreTipoH(),
                t.getDescripcionTipoH(),
                t.getCapacidadTipoH(),
                t.getPrecioBaseTipoH(),
                t.getDescuentoLargaEstadia(),
                t.getMinimoDiasDescuento());
    }

    public static TipoHabitacion toEntity(TipoHabitacionDto dto) {
        if (dto == null) {
            return null;
        }
        TipoHabitacion t = new TipoHabitacion();
        t.setId(dto.id());
        t.setCodTipoH(dto.codTipoH());
        t.setNombreTipoH(dto.nombreTipoH());
        t.setDescripcionTipoH(dto.descripcionTipoH());
        t.setCapacidadTipoH(dto.capacidadTipoH());
        t.setPrecioBaseTipoH(dto.precioBaseTipoH());
        t.setDescuentoLargaEstadia(dto.descuentoLargaEstadia() == null ? BigDecimal.ZERO : dto.descuentoLargaEstadia());
        t.setMinimoDiasDescuento(dto.minimoDiasDescuento() == null ? 0 : dto.minimoDiasDescuento());
        return t;
    }
}

