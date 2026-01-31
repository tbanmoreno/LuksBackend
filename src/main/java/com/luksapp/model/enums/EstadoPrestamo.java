package com.luksapp.model.enums;

public enum EstadoPrestamo {
    PENDIENTE_APROBACION, // Cuando el usuario lo pide
    ACTIVO,               // Cuando ya tiene el dinero
    PAGADO,               // Deuda saldada
    INCUMPLIMIENTO,       // Mora
    RECHAZADO             // Si no cumple requisitos
}