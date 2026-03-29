package dev.leogonzalez.reservation_backend.repository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.leogonzalez.reservation_backend.model.entity.Reserva;
import dev.leogonzalez.reservation_backend.model.enums.EstadoReserva;

public interface ReservaRepository extends JpaRepository<Reserva, UUID> {

    boolean existsByCliente_Id(Long clienteId);

    List<Reserva> findByHabitacion_IdAndEstadoReservaIn(Long habitacionId, Collection<EstadoReserva> estados);
}

