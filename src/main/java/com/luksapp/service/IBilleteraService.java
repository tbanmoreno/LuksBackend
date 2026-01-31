package com.luksapp.service;

import com.luksapp.dto.BilleteraDTO;
import com.luksapp.dto.TransferenciaDTO;
import com.luksapp.model.Billetera;
import com.luksapp.model.Cliente;
import com.luksapp.model.Transaccion;
import java.math.BigDecimal;
import java.util.List; // ✅ No olvidar importar List

public interface IBilleteraService {
    void crearBilletera(Cliente cliente);
    BilleteraDTO consultarSaldo(Long idUsuario);
    BilleteraDTO consultarSaldoPorToken(String telefono);

    Transaccion recargar(Long idUsuario, BigDecimal monto);
    Transaccion transferir(TransferenciaDTO dto);

    // ✅ NUEVO MÉTODO AGREGADO
    List<Transaccion> listarMovimientos(String telefono);

    Billetera obtenerPorUsuario(String identificador);

    String obtenerNombreDestinatario(String telefono);
}