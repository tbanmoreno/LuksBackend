package com.luksapp.service.impl;

import com.luksapp.dto.AdminStatsDTO;
import com.luksapp.dto.ClienteResumenDTO;
import com.luksapp.exception.BusinessException;
import com.luksapp.model.Billetera;
import com.luksapp.model.Cliente;
import com.luksapp.model.Transaccion;
import com.luksapp.model.enums.EstadoBilletera;
import com.luksapp.model.enums.EstadoPrestamo;
import com.luksapp.repository.*; // Importar todos los repos
import com.luksapp.service.IAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // Importar

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements IAdminService {

    private final ClienteRepository clienteRepository;
    private final BilleteraRepository billeteraRepository;
    private final PrestamoRepository prestamoRepository;
    private final TransaccionRepository transaccionRepository;
    private final BolsilloRepository bolsilloRepository; // ✅ 1. Inyectamos el nuevo repo

    @Override
    public AdminStatsDTO obtenerEstadisticasGenerales() {
        // Datos existentes
        long totalClientes = clienteRepository.count();
        BigDecimal totalDineroWallet = billeteraRepository.sumarSaldoTotalGlobal();
        long totalPrestamos = prestamoRepository.countByEstado(EstadoPrestamo.ACTIVO);
        BigDecimal carteraActiva = prestamoRepository.sumarCarteraPorEstado(EstadoPrestamo.ACTIVO);


        BigDecimal totalCartera = prestamoRepository.sumarCarteraTotal();
        if (totalCartera == null) {
            totalCartera = BigDecimal.ZERO; // Evitamos nulos
        }

        // ✅ 2. Nuevos Datos de Ahorro
        long totalCaletas = bolsilloRepository.countByActivaTrue();
        BigDecimal totalAhorrado = bolsilloRepository.sumarSaldoTotalBolsillos();

        // ✅ 3. Retornamos el DTO actualizado
        return new AdminStatsDTO(
                totalClientes,
                totalDineroWallet,
                totalPrestamos,
                carteraActiva,
                totalAhorrado,    // Nuevo
                totalCaletas      // Nuevo
        );
    }

    // ... (El resto de métodos listarTransaccionesGlobales, listarClientes, etc. quedan IGUAL) ...
    // Solo asegúrate de mantener el resto de la clase como estaba.
    @Override
    public List<Transaccion> listarTransaccionesGlobales() {
        return transaccionRepository.findAllByOrderByFechaDesc();
    }

    @Override
    public List<Transaccion> listarTransaccionesPorUsuario(Long idUsuario) {
        Billetera billetera = billeteraRepository.findByCliente_IdUsuario(idUsuario)
                .orElseThrow(() -> new BusinessException("El usuario no tiene billetera"));
        return transaccionRepository.findByBilletera_IdBilleteraOrderByFechaDesc(billetera.getIdBilletera());
    }

    @Override
    public List<ClienteResumenDTO> listarClientes() {
        List<Cliente> clientes = clienteRepository.findAll();
        List<ClienteResumenDTO> resumenes = new ArrayList<>();
        for (Cliente c : clientes) {
            billeteraRepository.findByCliente_IdUsuario(c.getIdUsuario())
                    .ifPresent(b -> {
                        resumenes.add(new ClienteResumenDTO(
                                c.getIdUsuario(),
                                c.getNombreCompleto(),
                                c.getTelefono(),
                                c.getEmail(),
                                b.getSaldo(),
                                b.getEstado().name()
                        ));
                    });
        }
        return resumenes;
    }

    @Override
    @Transactional
    public void toggleBloqueoBilletera(Long idUsuario) {
        Billetera billetera = billeteraRepository.findByCliente_IdUsuario(idUsuario)
                .orElseThrow(() -> new BusinessException("Billetera no encontrada"));
        if (billetera.getEstado() == EstadoBilletera.ACTIVA) {
            billetera.setEstado(EstadoBilletera.BLOQUEADA);
        } else {
            billetera.setEstado(EstadoBilletera.ACTIVA);
        }
        billeteraRepository.save(billetera);
    }
}