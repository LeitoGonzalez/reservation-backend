package dev.leogonzalez.reservation_backend.service;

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
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    public LoginResponse login(LoginRequest req) {
        Usuario u = usuarioRepository.findByUsername(req.username())
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials."));
        if (!passwordEncoder.matches(req.password(), u.getPassword())) {
            throw new UnauthorizedException("Invalid credentials.");
        }
        String token = jwtProvider.generateToken(u.getUsername(), u.getRol());
        return new LoginResponse(token, u.getUsername(), u.getRol());
    }
}

