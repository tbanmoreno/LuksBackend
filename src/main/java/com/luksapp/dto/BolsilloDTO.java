package com.luksapp.dto;

import java.math.BigDecimal;

public record BolsilloDTO(
        Long idBolsillo,
        String nombre,
        BigDecimal saldo,
        BigDecimal metaAhorro,
        BigDecimal porcentajeRendimiento, // Para mostrar "Ganas el 0.5%"
        BigDecimal proyeccionGananciaMensual // Dato calculado para motivar al usuario
) {}