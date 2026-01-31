package com.example.leads.config;

import com.example.leads.model.Role;
import com.example.leads.model.User;
import com.example.leads.repository.RoleRepository;
import com.example.leads.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(UserRepository userRepository, RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            // Crear Roles
            Role adminRole = createRoleIfNotFound(roleRepository, "ADMIN");
            Role userRole = createRoleIfNotFound(roleRepository, "USER");

            // Crear Usuarios
            createUserIfNotFound(userRepository, "admin@leads.com", "admin123", "Administrador", adminRole,
                    passwordEncoder);
            createUserIfNotFound(userRepository, "user@leads.com", "user123", "Usuario Test", userRole,
                    passwordEncoder);
        };
    }

    private Role createRoleIfNotFound(RoleRepository roleRepository, String nombre) {
        return roleRepository.findByNombre(nombre).orElseGet(() -> {
            Role role = new Role(nombre);
            return roleRepository.save(role);
        });
    }

    private void createUserIfNotFound(UserRepository userRepository, String email, String password, String nombre,
            Role role, PasswordEncoder passwordEncoder) {
        if (!userRepository.existsByEmail(email)) {
            User user = new User();
            user.setNombre(nombre);
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(password));
            user.setActivo(true);
            user.setRoles(new HashSet<>(Collections.singletonList(role)));
            userRepository.save(user);
        }
    }
}
