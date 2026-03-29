package dev.leogonzalez.reservation_backend.dto;

import java.math.BigDecimal;

public record IngresoMensualComparacionDto(String mes, BigDecimal anoActual, BigDecimal anoAnterior) {
}
