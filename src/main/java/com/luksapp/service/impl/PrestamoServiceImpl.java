package com.luksapp.service.impl;

import com.luksapp.dto.SolicitudPrestamoDTO;
import com.luksapp.exception.BusinessException;
import com.luksapp.model.*;
import com.luksapp.model.enums.*;
import com.luksapp.repository.*;
import com.luksapp.service.IPrestamoService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PrestamoServiceImpl implements IPrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final ClienteRepository clienteRepository;
    private final BilleteraRepository billeteraRepository;
    private final TransaccionRepository transaccionRepository;
    private final AbonoPrestamoRepository abonoRepository;

    // Tasa fija del 2.2% Mensual
    private static final BigDecimal TASA_INTERES = new BigDecimal("0.0220");

    @Override
    @Transactional
    public Prestamo solicitar(SolicitudPrestamoDTO dto) {
        Cliente cliente = clienteRepository.findById(dto.idCliente())
                .orElseThrow(() -> new BusinessException("Cliente no existe"));

        // Regla: Solo 1 préstamo activo a la vez
        boolean tieneDeuda = !prestamoRepository.findByCliente_IdUsuarioAndEstado(cliente.getIdUsuario(), EstadoPrestamo.ACTIVO).isEmpty();
        if (tieneDeuda) throw new BusinessException("Ya tienes un préstamo activo.");

        Prestamo prestamo = Prestamo.builder()
                .montoPrincipal(dto.monto())
                .saldoPendiente(dto.monto())
                .tasaInteres(TASA_INTERES)
                .plazoMeses(dto.cuotas())
                .estado(EstadoPrestamo.PENDIENTE_APROBACION)
                .cliente(cliente)
                .build();

        return prestamoRepository.save(prestamo);
    }

    @Override
    @Transactional
    public Prestamo desembolsar(Long idPrestamo) {
        Prestamo prestamo = prestamoRepository.findById(idPrestamo)
                .orElseThrow(() -> new BusinessException("Préstamo no encontrado"));

        if (prestamo.getEstado() != EstadoPrestamo.PENDIENTE_APROBACION) {
            throw new BusinessException("El préstamo no está pendiente de aprobación.");
        }

        // Obtener Billetera
        Billetera billetera = billeteraRepository.findByCliente_IdUsuario(prestamo.getCliente().getIdUsuario())
                .orElseThrow(() -> new BusinessException("Usuario sin billetera"));

        // 1. Aumentar Saldo Billetera
        billetera.setSaldo(billetera.getSaldo().add(prestamo.getMontoPrincipal()));
        billeteraRepository.save(billetera);

        // 2. Activar Préstamo
        prestamo.setEstado(EstadoPrestamo.ACTIVO);
        prestamo.setFechaDesembolso(LocalDateTime.now());

        // 3. Registrar en Historial (Dinero Entrante)
        Transaccion tx = Transaccion.builder()
                .billetera(billetera)
                .monto(prestamo.getMontoPrincipal())
                .tipo(TipoTransaccion.DESEMBOLSO_PRESTAMO)
                .estado("COMPLETADO")
                .descripcion("Préstamo aprobado")
                .fecha(LocalDateTime.now())
                .build();
        transaccionRepository.save(tx);

        return prestamoRepository.save(prestamo);
    }

    @Override
    @Transactional
    public AbonoPrestamo pagarCuota(Long idPrestamo, BigDecimal montoPago) {
        Prestamo prestamo = prestamoRepository.findById(idPrestamo)
                .orElseThrow(() -> new BusinessException("Préstamo no encontrado"));

        if (prestamo.getEstado() != EstadoPrestamo.ACTIVO) throw new BusinessException("El préstamo no está activo.");

        Billetera billetera = billeteraRepository.findByCliente_IdUsuario(prestamo.getCliente().getIdUsuario())
                .orElseThrow(() -> new BusinessException("Usuario sin billetera"));

        // 1. Verificar Fondos
        if (billetera.getSaldo().compareTo(montoPago) < 0) {
            throw new BusinessException("Saldo insuficiente en billetera.");
        }

        // 2. Cálculos (Interés vs Capital)
        BigDecimal interesCalculado = prestamo.getSaldoPendiente().multiply(prestamo.getTasaInteres());
        BigDecimal interesPagado = montoPago.min(interesCalculado); // Pagamos interés primero
        BigDecimal capitalAbonado = montoPago.subtract(interesPagado);

        // Si paga más de lo que debe, ajustamos
        if (capitalAbonado.compareTo(prestamo.getSaldoPendiente()) > 0) {
            capitalAbonado = prestamo.getSaldoPendiente();
        }

        // 3. Descontar de Billetera
        billetera.setSaldo(billetera.getSaldo().subtract(montoPago));
        billeteraRepository.save(billetera);

        // 4. Actualizar Préstamo
        prestamo.setSaldoPendiente(prestamo.getSaldoPendiente().subtract(capitalAbonado));
        if (prestamo.getSaldoPendiente().compareTo(BigDecimal.ZERO) <= 0) {
            prestamo.setEstado(EstadoPrestamo.PAGADO);
        }
        prestamoRepository.save(prestamo);

        // 5. Registrar Transacción (Salida de Dinero)
        Transaccion tx = Transaccion.builder()
                .billetera(billetera)
                .monto(montoPago.negate())
                .tipo(TipoTransaccion.PAGO_PRESTAMO)
                .estado("COMPLETADO")
                .descripcion("Abono a préstamo")
                .fecha(LocalDateTime.now())
                .build();
        transaccionRepository.save(tx);

        // 6. Generar Recibo (Abono)
        AbonoPrestamo abono = AbonoPrestamo.builder()
                .prestamo(prestamo)
                .montoTotal(montoPago)
                .interesAplicado(interesPagado)
                .capitalAplicado(capitalAbonado)
                .build();

        return abonoRepository.save(abono);
    }

    @Override
    public List<Prestamo> obtenerPrestamosActivos(Long idCliente) {
        return prestamoRepository.findByCliente_IdUsuarioAndEstado(idCliente, EstadoPrestamo.ACTIVO);
    }

    @Override
    public List<Prestamo> obtenerPendientes() {
        return prestamoRepository.findByEstado(EstadoPrestamo.PENDIENTE_APROBACION);
    }

    @Override
    @Transactional
    public Prestamo rechazar(Long idPrestamo) {
        Prestamo prestamo = prestamoRepository.findById(idPrestamo)
                .orElseThrow(() -> new BusinessException("Préstamo no encontrado"));

        if (prestamo.getEstado() != EstadoPrestamo.PENDIENTE_APROBACION) {
            throw new BusinessException("Solo se pueden rechazar solicitudes pendientes.");
        }

        prestamo.setEstado(EstadoPrestamo.RECHAZADO);
        return prestamoRepository.save(prestamo);
    }
}