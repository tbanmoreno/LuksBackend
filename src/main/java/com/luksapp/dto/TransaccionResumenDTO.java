package com.luksapp.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Para la lista de "Últimos Movimientos"
public record TransaccionResumenDTO(
        Long idTransaccion,
        String tipo, // P2P_ENVIAR, RETIRO, etc.
        BigDecimal monto, // Positivo o negativo según corresponda
        LocalDateTime fecha,
        String descripcion,
        String estado
) {}