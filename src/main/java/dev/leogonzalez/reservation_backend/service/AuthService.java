package dev.leogonzalez.reservation_backend.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import dev.leogonzalez.reservation_backend.config.security.JwtProvider;
import dev.leogonzalez.reservation_backend.dto.LoginRequest;
import dev.leogonzalez.reservation_backend.dto.LoginResponse;
import dev.leogonzalez.reservation_backend.exception.UnauthorizedException;
import dev.leogonzalez.reservation_backend.model.entity.Usuario;
import dev.leogonzalez.reservation_backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    public LoginResponse login(LoginRequest req) {
        String username = req.username() != null ? req.username().trim() : "";
        Usuario u = usuarioRepository.findByUsername(username)
                .or(() -> usuarioRepository.findByUsernameIgnoreCase(username))
                .orElseThrow(() -> {
                    log.warn("Login failed: User '{}' not found in database.", username);
                    return new UnauthorizedException("Invalid credentials.");
                });

        if (!passwordEncoder.matches(req.password(), u.getPassword())) {
            log.warn("Login failed: Password mismatch for user '{}'.", u.getUsername());
            throw new UnauthorizedException("Invalid credentials.");
        }

        String token = jwtProvider.generateToken(u.getUsername(), u.getRol());
        log.info("Login successful for user '{}' with role '{}'.", u.getUsername(), u.getRol());
        return new LoginResponse(token, u.getUsername(), u.getRol());
    }
}


