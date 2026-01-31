package com.luksapp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record SolicitudPrestamoDTO(
        @NotNull
        Long idCliente,

        @NotNull
        @DecimalMin(value = "10000.00", message = "El monto mínimo es $10.000")
        BigDecimal monto,

        @Min(value = 1, message = "Mínimo 1 cuota")
        int cuotas
) {}