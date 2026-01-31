package com.luksapp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record MovimientoBolsilloDTO(
        @NotNull(message = "El monto es requerido")
        @DecimalMin(value = "1000.00", message = "El monto mínimo es $1.000")
        BigDecimal monto
) {}