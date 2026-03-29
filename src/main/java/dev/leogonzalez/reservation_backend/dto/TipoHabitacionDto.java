package dev.leogonzalez.reservation_backend.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TipoHabitacionDto(
        Long id,
        @NotBlank String codTipoH,
        @NotBlank String nombreTipoH,
        @NotBlank String descripcionTipoH,
        @NotNull @Min(1) Integer capacidadTipoH,
        @NotNull @DecimalMin("0.0") BigDecimal precioBaseTipoH,
        @NotNull @DecimalMin("0.0") BigDecimal descuentoLargaEstadia,
        @NotNull @Min(0) Integer minimoDiasDescuento) {
}

