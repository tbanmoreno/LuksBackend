package com.luksapp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegistroClienteDTO(
        @NotBlank(message = "El nombre es requerido")
        String nombreCompleto,

        @NotBlank(message = "El teléfono es requerido")
        @Size(min = 10, max = 10, message = "El teléfono debe tener 10 dígitos")
        String telefono,

        @NotBlank(message = "El email es requerido")
        @Email(message = "Formato de email inválido")
        String email,

        @NotBlank(message = "La contraseña es requerida")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
        String password
) {}