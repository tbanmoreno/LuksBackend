package com.luksapp.service;

import com.luksapp.dto.AdminStatsDTO;
import com.luksapp.dto.ClienteResumenDTO;
import com.luksapp.model.Transaccion;
import java.util.List;

public interface IAdminService {
    AdminStatsDTO obtenerEstadisticasGenerales();

    // ✅ NUEVOS MÉTODOS
    List<Transaccion> listarTransaccionesGlobales();
    List<Transaccion> listarTransaccionesPorUsuario(Long idUsuario);
    List<ClienteResumenDTO> listarClientes();
    void toggleBloqueoBilletera(Long idUsuario);
}