package com.luksapp.dto;

import jakarta.validation.constraints.NotBlank;

// Record simple para recibir credenciales
public record LoginDTO(
        @NotBlank(message = "El identificador es requerido")
        String identificador, // Puede ser teléfono o email

        @NotBlank(message = "La contraseña es requerida")
        String password
) {}