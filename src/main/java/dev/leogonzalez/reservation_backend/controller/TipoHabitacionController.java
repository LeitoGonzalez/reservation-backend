package dev.leogonzalez.reservation_backend.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import dev.leogonzalez.reservation_backend.dto.TipoHabitacionDto;
import dev.leogonzalez.reservation_backend.dto.update.UpdateTipoHabitacionRequest;
import dev.leogonzalez.reservation_backend.service.TipoHabitacionService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/tipos-habitacion")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class TipoHabitacionController {
    private final TipoHabitacionService tipoHabitacionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<List<TipoHabitacionDto>> list() {
        return ResponseEntity.ok(tipoHabitacionService.list());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<TipoHabitacionDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(tipoHabitacionService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TipoHabitacionDto> create(@Valid @RequestBody TipoHabitacionDto dto) {
        TipoHabitacionDto created = tipoHabitacionService.create(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TipoHabitacionDto> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTipoHabitacionRequest req) {
        return ResponseEntity.ok(tipoHabitacionService.update(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        tipoHabitacionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

