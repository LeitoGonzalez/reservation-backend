package dev.leogonzalez.reservation_backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import dev.leogonzalez.reservation_backend.model.entity.Usuario;
import dev.leogonzalez.reservation_backend.model.enums.RolUsuario;
import dev.leogonzalez.reservation_backend.repository.UsuarioRepository;

@Configuration
public class BootstrapAdminConfig {

    @Bean
    CommandLineRunner bootstrapAdminUser(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap.admin.username:}") String username,
            @Value("${app.bootstrap.admin.password:}") String password) {
        return args -> {
            if (username == null || username.isBlank() || password == null || password.isBlank()) {
                return;
            }
            
            String u = username.trim();
            // Antes solo se creaba admin si la tabla estaba vacía; si ya había otro usuario
            // (p. ej. empleado), nunca existía admin y el login fallaba.
            if (usuarioRepository.findByUsername(u).isPresent()) {
                return;
            }
            Usuario admin = new Usuario();
            admin.setUsername(u);
            admin.setPassword(passwordEncoder.encode(password));
            admin.setRol(RolUsuario.ADMIN);
            usuarioRepository.save(admin);
        };
    }
}

