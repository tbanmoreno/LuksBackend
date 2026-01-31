package com.luksapp.dto;

import java.math.BigDecimal;

public record BilleteraResumenDTO(
        BigDecimal saldo,
        String moneda,
        String nombreUsuario // Para mostrar "Hola, Juan"
) {}