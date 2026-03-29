package dev.leogonzalez.reservation_backend.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.leogonzalez.reservation_backend.dto.UsuarioDto;
import dev.leogonzalez.reservation_backend.dto.UsuarioResponseDto;
import dev.leogonzalez.reservation_backend.exception.BusinessRuleViolationException;
import dev.leogonzalez.reservation_backend.exception.ResourceNotFoundException;
import dev.leogonzalez.reservation_backend.model.entity.Usuario;
import dev.leogonzalez.reservation_backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UsuarioResponseDto> list() {
        return usuarioRepository.findAll().stream()
                .map(u -> new UsuarioResponseDto(u.getId(), u.getUsername(), u.getRol()))
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDto get(Long id) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario not found."));
        return new UsuarioResponseDto(u.getId(), u.getUsername(), u.getRol());
    }

    @Transactional
    public UsuarioResponseDto create(UsuarioDto dto) {
        if (dto.password() == null || dto.password().trim().isEmpty()) {
            throw new BusinessRuleViolationException("Password is required.");
        }
        Usuario u = new Usuario();
        u.setUsername(dto.username());
        u.setPassword(passwordEncoder.encode(dto.password()));
        u.setRol(dto.rol());
        Usuario saved = usuarioRepository.save(u);
        return new UsuarioResponseDto(saved.getId(), saved.getUsername(), saved.getRol());
    }

    @Transactional
    public UsuarioResponseDto update(Long id, UsuarioDto dto) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario not found."));
        if (dto.username() != null && !dto.username().trim().isEmpty()) {
            u.setUsername(dto.username());
        }
        if (dto.password() != null && !dto.password().trim().isEmpty()) {
            u.setPassword(passwordEncoder.encode(dto.password()));
        }
        if (dto.rol() != null) {
            u.setRol(dto.rol());
        }
        Usuario saved = usuarioRepository.save(u);
        return new UsuarioResponseDto(saved.getId(), saved.getUsername(), saved.getRol());
    }

    @Transactional
    public void delete(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new ResourceNotFoundException("Usuario not found.");
        }
        usuarioRepository.deleteById(id);
    }
}

