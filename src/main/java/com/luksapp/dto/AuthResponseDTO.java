package com.luksapp.dto;

public record AuthResponseDTO(
        String token,
        String type, // "Bearer"
        String role   // Para que el frontend sepa si mostrar panel de Admin o Cliente
) {}