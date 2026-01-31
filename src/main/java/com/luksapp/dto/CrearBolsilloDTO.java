package com.luksapp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record CrearBolsilloDTO(
        @NotBlank(message = "El nombre de la caleta es requerido")
        String nombre,

        @DecimalMin(value = "0.00", message = "La meta debe ser positiva")
        BigDecimal metaAhorro // Opcional
) {}