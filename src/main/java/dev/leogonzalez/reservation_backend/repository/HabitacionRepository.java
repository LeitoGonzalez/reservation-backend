package dev.leogonzalez.reservation_backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.leogonzalez.reservation_backend.model.entity.Habitacion;

public interface HabitacionRepository extends JpaRepository<Habitacion, Long> {
    Optional<Habitacion> findByNroHabitacion(String nroHabitacion);

    long countByTipoHabitacion_Id(Long tipoHabitacionId);
}

