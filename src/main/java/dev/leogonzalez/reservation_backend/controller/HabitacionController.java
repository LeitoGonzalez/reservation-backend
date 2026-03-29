package dev.leogonzalez.reservation_backend.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import dev.leogonzalez.reservation_backend.dto.HabitacionDto;
import dev.leogonzalez.reservation_backend.dto.update.UpdateHabitacionRequest;
import dev.leogonzalez.reservation_backend.service.HabitacionService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/habitaciones")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class HabitacionController {
    private final HabitacionService habitacionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<List<HabitacionDto>> list() {
        return ResponseEntity.ok(habitacionService.list());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','EMPLEADO')")
    public ResponseEntity<HabitacionDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(habitacionService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HabitacionDto> create(@Valid @RequestBody HabitacionDto dto) {
        HabitacionDto created = habitacionService.create(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HabitacionDto> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateHabitacionRequest req) {
        return ResponseEntity.ok(habitacionService.update(id, req));
    }
}

