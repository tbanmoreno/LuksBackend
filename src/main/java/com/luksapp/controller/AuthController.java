package com.luksapp.controller;

import com.luksapp.dto.LoginDTO;
import com.luksapp.dto.LoginResponseDTO;
import com.luksapp.model.Administrador;
import com.luksapp.model.Cliente;
import com.luksapp.repository.AdministradorRepository;
import com.luksapp.repository.ClienteRepository;
import com.luksapp.security.JwtService; // ✅ IMPORTAR
import com.luksapp.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*") // CORS global ya está configurado en SecurityConfig, pero esto no estorba
@RequiredArgsConstructor
public class AuthController {

    private final ClienteRepository clienteRepository;
    private final AdministradorRepository administradorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService; // ✅ 1. Inyectamos el servicio JWT

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginDTO loginRequest) {

        // 1. Validar ADMINISTRADOR
        Optional<Administrador> adminOpt = administradorRepository.findByEmail(loginRequest.identificador());

        if (adminOpt.isPresent()) {
            Administrador admin = adminOpt.get();
            if (!passwordEncoder.matches(loginRequest.password(), admin.getPasswordHash())) {
                throw new BusinessException("Credenciales incorrectas");
            }

            // ✅ GENERAR TOKEN REAL PARA ADMIN
            // Nota: Admin implementa UserDetails? Si no, Spring Security podría quejarse.
            // Asumiendo que tus entidades implementan UserDetails o tienes un wrapper.
            // Si Admin NO implementa UserDetails, el jwtService.generateToken fallará.
            // SOLUCIÓN RÁPIDA: Crear un usuario de Spring 'ad hoc' para generar el token
            var userDetails = org.springframework.security.core.userdetails.User.builder()
                    .username(admin.getEmail())
                    .password(admin.getPasswordHash())
                    .roles("ADMIN")
                    .build();

            String jwtToken = jwtService.generateToken(userDetails);

            return ResponseEntity.ok(new LoginResponseDTO(
                    admin.getIdUsuario(),
                    admin.getNombreCompleto(),
                    "ADMIN",
                    jwtToken // ✅ Token Real
            ));
        }

        // 2. Validar CLIENTE
        Cliente cliente = clienteRepository.findByTelefono(loginRequest.identificador())
                .orElseThrow(() -> new BusinessException("Usuario no encontrado"));

        if (!passwordEncoder.matches(loginRequest.password(), cliente.getPasswordHash())) {
            throw new BusinessException("Credenciales incorrectas");
        }

        // ✅ GENERAR TOKEN REAL PARA CLIENTE
        var userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(cliente.getTelefono()) // El subject será el teléfono
                .password(cliente.getPasswordHash())
                .roles("CLIENTE")
                .build();

        String jwtToken = jwtService.generateToken(userDetails);

        return ResponseEntity.ok(new LoginResponseDTO(
                cliente.getIdUsuario(),
                cliente.getNombreCompleto(),
                "CLIENTE",
                jwtToken // ✅ Token Real
        ));
    }
}