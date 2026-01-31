package com.luksapp.mapper;

import com.luksapp.dto.RegistroClienteDTO;
import com.luksapp.model.Cliente;
import com.luksapp.model.enums.KycStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ClienteMapper {

    private final PasswordEncoder passwordEncoder;

    // Convertir DTO de Registro a Entidad Cliente
    public Cliente toEntity(RegistroClienteDTO dto) {
        return Cliente.builder()
                .nombreCompleto(dto.nombreCompleto())
                .telefono(dto.telefono())
                .email(dto.email())
                // Aquí delegamos la encriptación al mapper para limpiar el servicio
                .passwordHash(passwordEncoder.encode(dto.password()))
                .kycStatus(KycStatus.PENDIENTE)
                .build();
    }

    // Aquí podrías agregar toDTO() si necesitaras devolver datos del cliente al frontend
}