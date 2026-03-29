package dev.leogonzalez.reservation_backend.controller;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import dev.leogonzalez.reservation_backend.dto.ReservaDto;
import dev.leogonzalez.reservation_backend.dto.ReservaListItemDto;
import dev.leogonzalez.reservation_backend.dto.ReservaOverviewDto;
import dev.leogonzalez.reservation_backend.dto.ReservaResponseDto;
import dev.leogonzalez.reservation_backend.dto.UpdateEstadoReservaRequest;
import dev.leogonzalez.reservation_backend.service.ReservaService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/reservas")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
@SecurityRequirement(name = "bearerAuth")
public class ReservaController {

    /** Evita que rutas como {@code /reservas/overview} coincidan con {@code /reservas/{id}}. */
    private static final String RESERVA_NRO_UUID =
            "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}";

    private final ReservaService reservaService;

    @PostMapping
    public ResponseEntity<ReservaResponseDto> create(@Valid @RequestBody ReservaDto dto) {
        ReservaResponseDto created = reservaService.createReserva(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.nroReserva())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<List<ReservaListItemDto>> list() {
        return ResponseEntity.ok(reservaService.list());
    }

    @GetMapping("/overview")
    public ResponseEntity<ReservaOverviewDto> overview() {
        return ResponseEntity.ok(reservaService.overview());
    }

    @GetMapping("/calendario")
    public ResponseEntity<?> calendario(@RequestParam String desde, @RequestParam String hasta) {
        return ResponseEntity.ok(reservaService.getReservasPorHabitacionYDia(desde, hasta));
    }

    @GetMapping("/{id:" + RESERVA_NRO_UUID + "}")
    public ResponseEntity<ReservaResponseDto> get(@PathVariable UUID id) {
        return ResponseEntity.ok(reservaService.get(id));
    }

    @PutMapping("/{id:" + RESERVA_NRO_UUID + "}")
    public ResponseEntity<ReservaResponseDto> update(@PathVariable UUID id, @Valid @RequestBody ReservaDto dto) {
        return ResponseEntity.ok(reservaService.updateReserva(id, dto));
    }

    @PutMapping("/{id:" + RESERVA_NRO_UUID + "}/estado")
    public ResponseEntity<ReservaResponseDto> updateEstado(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateEstadoReservaRequest req) {
        return ResponseEntity.ok(reservaService.updateEstadoReserva(id, req.estadoReserva()));
    }

    @DeleteMapping("/{id:" + RESERVA_NRO_UUID + "}")
    public ResponseEntity<Void> cancel(@PathVariable UUID id) {
        reservaService.cancel(id);
        return ResponseEntity.noContent().build();
    }
}

