package dev.leogonzalez.reservation_backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.leogonzalez.reservation_backend.model.entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByDniCliente(String dniCliente);

    Optional<Cliente> findByEmailCliente(String emailCliente);
}

