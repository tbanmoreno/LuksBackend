package com.luksapp.dto;

import java.math.BigDecimal;

/**
 * DTO actualizado con métricas de Ahorro.
 */
public record AdminStatsDTO(
        long totalClientes,
        BigDecimal totalDineroCustodia, // Dinero en Billeteras (Corriente)
        long prestamosActivosCantidad,
        BigDecimal totalDineroPrestado,
        // ✅ NUEVOS CAMPOS
        BigDecimal totalDineroCaletas,  // Dinero en Ahorros
        long totalCaletasActivas
) {}