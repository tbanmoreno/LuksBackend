package com.luksapp.model.enums;

public enum TipoTransaccion {
    P2P_ENVIAR,
    P2P_RECIBIR,
    RECARGA,
    RETIRO,
    DESEMBOLSO_PRESTAMO,
    PAGO_PRESTAMO,
    // ✅ NUEVOS TIPOS PARA CALETAS
    TRASLADO_A_BOLSILLO,  // Billetera -> Caleta
    RETIRO_DE_BOLSILLO,   // Caleta -> Billetera
    RENDIMIENTO_BOLSILLO  // Dinero "mágico" ganado por intereses
}