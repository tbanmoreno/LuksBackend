package com.luksapp.service;

import com.luksapp.dto.SolicitudPrestamoDTO;
import com.luksapp.model.AbonoPrestamo;
import com.luksapp.model.Prestamo;
import java.math.BigDecimal;
import java.util.List;

public interface IPrestamoService {
    Prestamo solicitar(SolicitudPrestamoDTO dto);
    Prestamo desembolsar(Long idPrestamo);
    AbonoPrestamo pagarCuota(Long idPrestamo, BigDecimal montoPago);
    List<Prestamo> obtenerPrestamosActivos(Long idCliente);
    List<Prestamo> obtenerPendientes();
    Prestamo rechazar(Long idPrestamo);
}