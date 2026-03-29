package dev.leogonzalez.reservation_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.leogonzalez.reservation_backend.dto.HabitacionDto;
import dev.leogonzalez.reservation_backend.dto.update.UpdateHabitacionRequest;
import dev.leogonzalez.reservation_backend.exception.ResourceNotFoundException;
import dev.leogonzalez.reservation_backend.model.entity.Habitacion;
import dev.leogonzalez.reservation_backend.repository.HabitacionRepository;
import dev.leogonzalez.reservation_backend.service.mapper.HabitacionMapper;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HabitacionService {
    private final HabitacionRepository habitacionRepository;
    private final TipoHabitacionService tipoHabitacionService;

    @Transactional(readOnly = true)
    public List<HabitacionDto> list() {
        return habitacionRepository.findAll().stream().map(HabitacionMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public Habitacion getEntity(Long id) {
        return habitacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Habitacion not found."));
    }

    @Transactional(readOnly = true)
    public HabitacionDto get(Long id) {
        return HabitacionMapper.toDto(getEntity(id));
    }

    @Transactional
    public HabitacionDto create(HabitacionDto dto) {
        Habitacion h = new Habitacion();
        h.setNroHabitacion(dto.nroHabitacion());
        h.setEstadoHabitacion(dto.estadoHabitacion());
        h.setTipoHabitacion(tipoHabitacionService.getEntity(dto.tipoHabitacionId()));
        return HabitacionMapper.toDto(habitacionRepository.save(h));
    }

    @Transactional
    public HabitacionDto update(Long id, UpdateHabitacionRequest req) {
        Habitacion h = getEntity(id);
        h.setNroHabitacion(req.nroHabitacion());
        h.setEstadoHabitacion(req.estadoHabitacion());
        h.setTipoHabitacion(tipoHabitacionService.getEntity(req.tipoHabitacionId()));
        return HabitacionMapper.toDto(habitacionRepository.save(h));
    }
}

