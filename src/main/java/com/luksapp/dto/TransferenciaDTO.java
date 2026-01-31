package com.luksapp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

// Datos para enviar dinero a otro usuario
public record TransferenciaDTO(
        @NotNull(message = "El ID de origen es requerido")
        Long idUsuarioOrigen,

        @NotBlank(message = "El teléfono destino es requerido")
        String telefonoDestino,

        @NotNull(message = "El monto es requerido")
        @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
        BigDecimal monto,

        String mensaje // Opcional
) {}