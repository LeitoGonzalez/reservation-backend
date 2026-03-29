package dev.leogonzalez.reservation_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.leogonzalez.reservation_backend.dto.TipoHabitacionDto;
import dev.leogonzalez.reservation_backend.dto.update.UpdateTipoHabitacionRequest;
import dev.leogonzalez.reservation_backend.exception.BusinessRuleViolationException;
import dev.leogonzalez.reservation_backend.exception.ResourceNotFoundException;
import dev.leogonzalez.reservation_backend.model.entity.TipoHabitacion;
import dev.leogonzalez.reservation_backend.repository.HabitacionRepository;
import dev.leogonzalez.reservation_backend.repository.TipoHabitacionRepository;
import dev.leogonzalez.reservation_backend.service.mapper.TipoHabitacionMapper;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TipoHabitacionService {
    private final TipoHabitacionRepository tipoHabitacionRepository;
    private final HabitacionRepository habitacionRepository;

    @Transactional(readOnly = true)
    public List<TipoHabitacionDto> list() {
        return tipoHabitacionRepository.findAll().stream().map(TipoHabitacionMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public TipoHabitacion getEntity(Long id) {
        return tipoHabitacionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TipoHabitacion not found."));
    }

    @Transactional(readOnly = true)
    public TipoHabitacionDto get(Long id) {
        return TipoHabitacionMapper.toDto(getEntity(id));
    }

    @Transactional
    public TipoHabitacionDto create(TipoHabitacionDto dto) {
        TipoHabitacion t = TipoHabitacionMapper.toEntity(dto);
        t.setId(null);
        return TipoHabitacionMapper.toDto(tipoHabitacionRepository.save(t));
    }

    @Transactional
    public TipoHabitacionDto update(Long id, UpdateTipoHabitacionRequest req) {
        TipoHabitacion t = getEntity(id);
        t.setNombreTipoH(req.nombreTipoH());
        t.setDescripcionTipoH(req.descripcionTipoH());
        t.setPrecioBaseTipoH(req.precioBaseTipoH());
        return TipoHabitacionMapper.toDto(tipoHabitacionRepository.save(t));
    }

    @Transactional
    public void delete(Long id) {
        getEntity(id);
        if (habitacionRepository.countByTipoHabitacion_Id(id) > 0) {
            throw new BusinessRuleViolationException(
                    "No se puede eliminar el tipo: hay habitaciones que lo usan.");
        }
        tipoHabitacionRepository.deleteById(id);
    }
}

