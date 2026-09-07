package dev.leogonzalez.reservation_backend.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import dev.leogonzalez.reservation_backend.model.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByUsername(String username);
    Optional<Usuario> findByUsernameIgnoreCase(String username);
}

