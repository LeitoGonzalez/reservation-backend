package dev.leogonzalez.reservation_backend.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.leogonzalez.reservation_backend.dto.CalendarioHabitacionDto;
import dev.leogonzalez.reservation_backend.dto.IngresoMensualComparacionDto;
import dev.leogonzalez.reservation_backend.dto.ReservaDto;
import dev.leogonzalez.reservation_backend.dto.ReservaCalendarioItemDto;
import dev.leogonzalez.reservation_backend.dto.ReservaListItemDto;
import dev.leogonzalez.reservation_backend.dto.ReservaOverviewDto;
import dev.leogonzalez.reservation_backend.dto.ReservaPorTipoPopularDto;
import dev.leogonzalez.reservation_backend.dto.ReservaResponseDto;
import dev.leogonzalez.reservation_backend.exception.BusinessRuleViolationException;
import dev.leogonzalez.reservation_backend.exception.ResourceNotFoundException;
import dev.leogonzalez.reservation_backend.model.entity.Cliente;
import dev.leogonzalez.reservation_backend.model.entity.Habitacion;
import dev.leogonzalez.reservation_backend.model.entity.Reserva;
import dev.leogonzalez.reservation_backend.model.enums.EstadoHabitacion;
import dev.leogonzalez.reservation_backend.model.enums.EstadoReserva;
import dev.leogonzalez.reservation_backend.repository.HabitacionRepository;
import dev.leogonzalez.reservation_backend.repository.ReservaRepository;
import dev.leogonzalez.reservation_backend.service.mapper.HabitacionMapper;
import dev.leogonzalez.reservation_backend.service.mapper.ReservaMapper;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReservaService {

    private static final String[] MESES_CORTOS = {
        "Ene", "Feb", "Mar", "Abr", "May", "Jun", "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"
    };

    private static final DateTimeFormatter ISO_DIA = DateTimeFormatter.ISO_LOCAL_DATE;

    private final ReservaRepository reservaRepository;
    private final ClienteService clienteService;
    private final HabitacionService habitacionService;
    private final HabitacionRepository habitacionRepository;

    @Transactional(readOnly = true)
    public List<ReservaListItemDto> list() {
        return reservaRepository.findAll().stream()
                .sorted(Comparator.comparing(
                                Reserva::getFechaReserva,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .reversed())
                .map(ReservaMapper::toListItemDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReservaResponseDto get(UUID id) {
        return ReservaMapper.toResponseDto(getEntity(id));
    }

    @Transactional(readOnly = true)
    public Reserva getEntity(UUID id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reserva not found."));
    }

    public void validarReserva(Reserva reserva) {
        if (reserva.getFechaHoraEntrada() == null || reserva.getFechaHoraSalida() == null) {
            throw new BusinessRuleViolationException("fechaHoraEntrada and fechaHoraSalida are required.");
        }
        if (!reserva.getFechaHoraEntrada().isBefore(reserva.getFechaHoraSalida())) {
            throw new BusinessRuleViolationException("fechaHoraEntrada must be before fechaHoraSalida.");
        }
        Habitacion hab = reserva.getHabitacion();
        if (hab == null) {
            throw new BusinessRuleViolationException("habitacion is required.");
        }
        if (hab.getEstadoHabitacion() != EstadoHabitacion.DISPONIBLE) {
            throw new BusinessRuleViolationException("Habitacion is not available.");
        }
        LocalDate nuevaEntrada = reserva.getFechaHoraEntrada().toLocalDate();
        LocalDate nuevaSalida = reserva.getFechaHoraSalida().toLocalDate();
        UUID selfId = reserva.getNroReserva();
        List<Reserva> candidatas = reservaRepository.findByHabitacion_IdAndEstadoReservaIn(
                hab.getId(), List.of(EstadoReserva.PENDIENTE, EstadoReserva.CONFIRMADA));
        boolean solapa = candidatas.stream()
                .filter(o -> selfId == null || !o.getNroReserva().equals(selfId))
                .anyMatch(o -> {
                    LocalDate oEnt = o.getFechaHoraEntrada().toLocalDate();
                    LocalDate oSal = o.getFechaHoraSalida().toLocalDate();
                    return !oEnt.isAfter(nuevaSalida) && !oSal.isBefore(nuevaEntrada);
                });
        if (solapa) {
            throw new BusinessRuleViolationException(
                    "La habitación ya tiene una reserva activa que incluye esas fechas.");
        }
        if (reserva.getEstadoReserva() == null) {
            reserva.setEstadoReserva(EstadoReserva.PENDIENTE);
        }
    }

    public BigDecimal calcularPrecio(Reserva reserva) {
        BigDecimal base = reserva.getHabitacion().getTipoHabitacion().getPrecioBaseTipoH();
        if (base == null) {
            base = BigDecimal.ZERO;
        }
        long dias = ChronoUnit.DAYS.between(
                reserva.getFechaHoraEntrada().toLocalDate(),
                reserva.getFechaHoraSalida().toLocalDate());
        if (dias <= 0) {
            // Minimum 1 day.
            dias = 1;
        }
        BigDecimal precio = base.multiply(BigDecimal.valueOf(dias));

        Integer minimo = reserva.getHabitacion().getTipoHabitacion().getMinimoDiasDescuento();
        BigDecimal descuento = reserva.getHabitacion().getTipoHabitacion().getDescuentoLargaEstadia();
        if (minimo == null) {
            minimo = 0;
        }
        if (descuento == null) {
            descuento = BigDecimal.ZERO;
        }
        if (dias >= minimo && descuento.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal factor = BigDecimal.ONE.subtract(descuento.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
            precio = precio.multiply(factor);
        }
        return precio.setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional
    public ReservaResponseDto createReserva(ReservaDto dto) {
        Reserva r = new Reserva();
        r.setCliente(clienteService.getEntity(dto.clienteId()));
        r.setHabitacion(habitacionService.getEntity(dto.habitacionId()));
        r.setFechaHoraEntrada(dto.fechaHoraEntrada());
        r.setFechaHoraSalida(dto.fechaHoraSalida());
        r.setEstadoReserva(EstadoReserva.PENDIENTE);

        validarReserva(r);
        r.setPrecioTotal(calcularPrecio(r));

        Reserva saved = reservaRepository.save(r);
        return ReservaMapper.toResponseDto(saved);
    }

    @Transactional
    public ReservaResponseDto updateReserva(UUID id, ReservaDto dto) {
        Reserva r = getEntity(id);
        if (r.getEstadoReserva() == EstadoReserva.CANCELADA || r.getEstadoReserva() == EstadoReserva.FINALIZADA) {
            throw new BusinessRuleViolationException("Cannot update a cancelled/finalized reservation.");
        }
        r.setCliente(clienteService.getEntity(dto.clienteId()));
        r.setHabitacion(habitacionService.getEntity(dto.habitacionId()));
        r.setFechaHoraEntrada(dto.fechaHoraEntrada());
        r.setFechaHoraSalida(dto.fechaHoraSalida());

        validarReserva(r);
        r.setPrecioTotal(calcularPrecio(r));
        return ReservaMapper.toResponseDto(reservaRepository.save(r));
    }

    @Transactional
    public ReservaResponseDto updateEstadoReserva(UUID id, EstadoReserva nuevoEstado) {
        Reserva r = getEntity(id);
        EstadoReserva actual = r.getEstadoReserva();
        if (!isValidTransition(actual, nuevoEstado)) {
            throw new BusinessRuleViolationException("Invalid estadoReserva transition.");
        }
        r.setEstadoReserva(nuevoEstado);
        return ReservaMapper.toResponseDto(reservaRepository.save(r));
    }

    @Transactional
    public void cancel(UUID id) {
        Reserva r = getEntity(id);
        if (!isValidTransition(r.getEstadoReserva(), EstadoReserva.CANCELADA)) {
            throw new BusinessRuleViolationException("Cannot cancel in current estadoReserva.");
        }
        r.setEstadoReserva(EstadoReserva.CANCELADA);
        reservaRepository.save(r);
    }

    private static boolean isValidTransition(EstadoReserva from, EstadoReserva to) {
        if (from == null || to == null) {
            return false;
        }
        return switch (from) {
            case PENDIENTE -> to == EstadoReserva.CONFIRMADA || to == EstadoReserva.CANCELADA;
            case CONFIRMADA -> to == EstadoReserva.CANCELADA || to == EstadoReserva.FINALIZADA || to == EstadoReserva.NOSHOW;
            default -> false;
        };
    }

    @Transactional(readOnly = true)
    public ReservaOverviewDto overview() {
        List<Reserva> all = reservaRepository.findAll();
        long total = all.size();
        long pendientes = all.stream().filter(r -> r.getEstadoReserva() == EstadoReserva.PENDIENTE).count();
        long confirmadas = all.stream().filter(r -> r.getEstadoReserva() == EstadoReserva.CONFIRMADA).count();
        long canceladas = all.stream().filter(r -> r.getEstadoReserva() == EstadoReserva.CANCELADA).count();
        long finalizadas = all.stream().filter(r -> r.getEstadoReserva() == EstadoReserva.FINALIZADA).count();
        long noShow = all.stream().filter(r -> r.getEstadoReserva() == EstadoReserva.NOSHOW).count();
        List<ReservaListItemDto> recientes = all.stream()
                .sorted(Comparator.comparing(
                                Reserva::getFechaReserva,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .reversed())
                .limit(10)
                .map(ReservaMapper::toListItemDto)
                .toList();
        BigDecimal ingresosTotales = all.stream()
                .filter(r -> r.getEstadoReserva() == EstadoReserva.FINALIZADA)
                .filter(r -> r.getPrecioTotal() != null)
                .map(Reserva::getPrecioTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        Map<String, Long> ocupacion = all.stream()
                .filter(r -> r.getFechaHoraEntrada() != null)
                .collect(Collectors.groupingBy(
                        r -> ISO_DIA.format(r.getFechaHoraEntrada().toLocalDate()), Collectors.counting()));

        int anio = LocalDate.now().getYear();
        List<IngresoMensualComparacionDto> ingresosMensual = new ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            YearMonth ym = YearMonth.of(anio, m);
            YearMonth ymAnt = YearMonth.of(anio - 1, m);
            ingresosMensual.add(new IngresoMensualComparacionDto(
                    MESES_CORTOS[m - 1],
                    sumFinalizedInMonth(all, ym),
                    sumFinalizedInMonth(all, ymAnt)));
        }

        Map<String, Long> porTipoMap = all.stream()
                .filter(r -> r.getEstadoReserva() != EstadoReserva.CANCELADA)
                .filter(r -> r.getHabitacion() != null && r.getHabitacion().getTipoHabitacion() != null)
                .collect(Collectors.groupingBy(
                        r -> {
                            String n = r.getHabitacion().getTipoHabitacion().getNombreTipoH();
                            return n == null || n.isBlank() ? "Sin tipo" : n.trim();
                        },
                        Collectors.counting()));
        List<ReservaPorTipoPopularDto> porTipo = porTipoMap.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(e -> new ReservaPorTipoPopularDto(e.getKey(), e.getValue()))
                .toList();
        long totalActivasPorTipo = porTipo.stream().mapToLong(ReservaPorTipoPopularDto::cantidad).sum();

        return new ReservaOverviewDto(
                total,
                pendientes,
                confirmadas,
                canceladas,
                finalizadas,
                noShow,
                recientes,
                ocupacion,
                ingresosTotales,
                ingresosMensual,
                porTipo,
                totalActivasPorTipo);
    }

    private static BigDecimal sumFinalizedInMonth(List<Reserva> all, YearMonth ym) {
        return all.stream()
                .filter(r -> r.getEstadoReserva() == EstadoReserva.FINALIZADA)
                .filter(r -> r.getPrecioTotal() != null)
                .filter(r -> r.getFechaHoraSalida() != null)
                .filter(r -> YearMonth.from(r.getFechaHoraSalida().toLocalDate()).equals(ym))
                .map(Reserva::getPrecioTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional(readOnly = true)
    public List<CalendarioHabitacionDto> getReservasPorHabitacionYDia(String desde, String hasta) {
        LocalDate d = LocalDate.parse(desde);
        LocalDate h = LocalDate.parse(hasta);

        List<Reserva> reservas = reservaRepository.findAll().stream()
                .filter(r -> r.getFechaHoraEntrada() != null && r.getFechaHoraSalida() != null)
                .filter(r -> r.getEstadoReserva() == EstadoReserva.PENDIENTE
                        || r.getEstadoReserva() == EstadoReserva.CONFIRMADA)
                .filter(r -> {
                    LocalDate e = r.getFechaHoraEntrada().toLocalDate();
                    LocalDate s = r.getFechaHoraSalida().toLocalDate();
                    return !e.isAfter(h) && !s.isBefore(d);
                })
                .toList();

        Map<Long, List<Reserva>> byHabitacion = reservas.stream()
                .filter(r -> r.getHabitacion() != null && r.getHabitacion().getId() != null)
                .collect(Collectors.groupingBy(r -> r.getHabitacion().getId()));

        return habitacionRepository.findAll().stream()
                .sorted(Comparator.comparing(Habitacion::getNroHabitacion))
                .map(hab -> {
                    List<ReservaCalendarioItemDto> items = byHabitacion.getOrDefault(hab.getId(), List.of()).stream()
                            .sorted(Comparator.comparing(Reserva::getFechaHoraEntrada))
                            .map(r -> {
                                Cliente cl = r.getCliente();
                                String nombre = cl != null ? cl.getNombreCliente() : "";
                                String dni = cl != null ? cl.getDniCliente() : "";
                                return new ReservaCalendarioItemDto(
                                        r.getNroReserva(),
                                        r.getFechaHoraEntrada(),
                                        r.getFechaHoraSalida(),
                                        r.getEstadoReserva(),
                                        nombre,
                                        dni);
                            })
                            .toList();
                    return new CalendarioHabitacionDto(HabitacionMapper.toDto(hab), items);
                })
                .toList();
    }
}

