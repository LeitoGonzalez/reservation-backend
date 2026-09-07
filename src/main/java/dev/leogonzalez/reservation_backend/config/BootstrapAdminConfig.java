package dev.leogonzalez.reservation_backend.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private static final Logger log = LoggerFactory.getLogger(BootstrapAdminConfig.class);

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
            var existing = usuarioRepository.findByUsername(u)
                    .or(() -> usuarioRepository.findByUsernameIgnoreCase(u));
            if (existing.isPresent()) {
                Usuario user = existing.get();
                if (!passwordEncoder.matches(password, user.getPassword())) {
                    user.setPassword(passwordEncoder.encode(password));
                    user.setRol(RolUsuario.ADMIN);
                    usuarioRepository.save(user);
                    log.info("Updated password for existing admin user '{}'.", user.getUsername());
                } else {
                    log.info("Admin user '{}' already exists and password is valid.", user.getUsername());
                }
                return;
            }
            Usuario admin = new Usuario();
            admin.setUsername(u);
            admin.setPassword(passwordEncoder.encode(password));
            admin.setRol(RolUsuario.ADMIN);
            usuarioRepository.save(admin);
            log.info("Created default admin user '{}'.", u);
        };
    }
}

