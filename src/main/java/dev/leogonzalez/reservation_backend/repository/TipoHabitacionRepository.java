package dev.leogonzalez.reservation_backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.leogonzalez.reservation_backend.model.entity.TipoHabitacion;

public interface TipoHabitacionRepository extends JpaRepository<TipoHabitacion, Long> {
    Optional<TipoHabitacion> findByCodTipoH(String codTipoH);
}

