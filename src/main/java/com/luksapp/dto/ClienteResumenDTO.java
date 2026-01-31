package com.luksapp.dto;

import java.math.BigDecimal;

public record ClienteResumenDTO(
        Long idUsuario,
        String nombre,
        String telefono,
        String email,
        BigDecimal saldo,
        String estadoBilletera // "ACTIVA" o "BLOQUEADA"
) {}