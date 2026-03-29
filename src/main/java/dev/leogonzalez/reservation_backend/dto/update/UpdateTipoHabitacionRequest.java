package dev.leogonzalez.reservation_backend.dto.update;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateTipoHabitacionRequest(
        @NotBlank String nombreTipoH,
        @NotBlank String descripcionTipoH,
        @NotNull @DecimalMin("0.0") BigDecimal precioBaseTipoH) {
}

