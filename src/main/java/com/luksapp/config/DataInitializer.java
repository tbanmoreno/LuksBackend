package com.luksapp.config;

import com.luksapp.model.Administrador;
import com.luksapp.repository.AdministradorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final AdministradorRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Verificar si ya existe algún administrador
        if (adminRepository.count() == 0) {
            System.out.println("⚡ CREANDO USUARIO ADMINISTRADOR POR DEFECTO...");

            Administrador admin = Administrador.builder()
                    .nombreCompleto("Super Administrador")
                    .passwordHash(passwordEncoder.encode("admin123")) // Contraseña segura
                    .fechaCreacion(LocalDateTime.now())
                    .email("admin@luksapp.com")
                    .lastLogin(LocalDateTime.now())
                    .build();

            adminRepository.save(admin);

            System.out.println("✅ ADMIN CREADO: User: admin@luksapp.com | Pass: admin123");
        } else {
            System.out.println("ℹ️ YA EXISTEN ADMINISTRADORES EN BASE DE DATOS.");
        }
    }
}