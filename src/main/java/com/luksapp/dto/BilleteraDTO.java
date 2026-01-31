package com.luksapp.dto;

import java.math.BigDecimal;

public record BilleteraDTO(
        Long idBilletera,
        Long idUsuario, // ✅ NUEVO CAMPO
        BigDecimal saldo,
        String moneda,
        String estado,
        String nombreUsuario
) {}