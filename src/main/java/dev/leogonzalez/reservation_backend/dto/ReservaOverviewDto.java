package dev.leogonzalez.reservation_backend.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ReservaOverviewDto(
        long total,
        long pendientes,
        long confirmadas,
        long canceladas,
        long finalizadas,
        long noShow,
        List<ReservaListItemDto> reservasRecientes,
        Map<String, Long> ocupacionPorDia,
        BigDecimal ingresosTotales,
        List<IngresoMensualComparacionDto> ingresosMensualesComparacion,
        List<ReservaPorTipoPopularDto> reservasPorTipoHabitacion,
        long totalReservasActivasPorTipo) {
}

