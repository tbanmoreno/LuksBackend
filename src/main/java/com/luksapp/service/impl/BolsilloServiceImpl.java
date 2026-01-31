package com.luksapp.service.impl;

import com.luksapp.dto.BolsilloDTO;
import com.luksapp.dto.CrearBolsilloDTO;
import com.luksapp.exception.BusinessException;
import com.luksapp.model.Billetera;
import com.luksapp.model.Bolsillo;
import com.luksapp.model.Transaccion;
import com.luksapp.model.enums.TipoTransaccion;
import com.luksapp.repository.BilleteraRepository;
import com.luksapp.repository.BolsilloRepository;
import com.luksapp.repository.TransaccionRepository;
import com.luksapp.service.IBolsilloService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BolsilloServiceImpl implements IBolsilloService {

    private final BolsilloRepository bolsilloRepository;
    private final BilleteraRepository billeteraRepository;
    private final TransaccionRepository transaccionRepository;

    @Override
    @Transactional
    public Bolsillo crearBolsillo(Long idUsuario, CrearBolsilloDTO dto) {
        Billetera billetera = billeteraRepository.findByCliente_IdUsuario(idUsuario)
                .orElseThrow(() -> new BusinessException("Usuario sin billetera activa"));

        // Validar límite de bolsillos (opcional, buena práctica)
        List<Bolsillo> activos = bolsilloRepository.findByBilletera_IdBilleteraAndActivaTrue(billetera.getIdBilletera());
        if (activos.size() >= 5) {
            throw new BusinessException("Has alcanzado el límite de 5 caletas activas.");
        }

        Bolsillo bolsillo = Bolsillo.builder()
                .nombreBolsillo(dto.nombre())
                .saldo(BigDecimal.ZERO)
                .metaAhorro(dto.metaAhorro() != null ? dto.metaAhorro() : BigDecimal.ZERO)
                .billetera(billetera)
                .activa(true)
                .build();

        return bolsilloRepository.save(bolsillo);
    }

    @Override
    public List<BolsilloDTO> listarBolsillos(Long idUsuario) {
        Billetera billetera = billeteraRepository.findByCliente_IdUsuario(idUsuario)
                .orElseThrow(() -> new BusinessException("Billetera no encontrada"));

        return bolsilloRepository.findByBilletera_IdBilleteraAndActivaTrue(billetera.getIdBilletera())
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public Bolsillo recargar(Long idUsuario, Long idBolsillo, BigDecimal monto) {
        // 1. Validaciones
        if (monto.compareTo(BigDecimal.ZERO) <= 0) throw new BusinessException("El monto debe ser positivo");

        Bolsillo bolsillo = obtenerBolsilloValidado(idUsuario, idBolsillo);
        Billetera billetera = bolsillo.getBilletera();

        if (billetera.getSaldo().compareTo(monto) < 0) {
            throw new BusinessException("Saldo insuficiente en tu billetera principal");
        }

        // 2. Movimiento de dinero
        billetera.setSaldo(billetera.getSaldo().subtract(monto)); // Resta de billetera
        bolsillo.setSaldo(bolsillo.getSaldo().add(monto));        // Suma a caleta

        // 3. Persistencia
        billeteraRepository.save(billetera);
        Bolsillo actualizado = bolsilloRepository.save(bolsillo);

        // 4. Auditoría (Registramos la salida de la billetera)
        registrarTransaccion(billetera, monto.negate(), TipoTransaccion.TRASLADO_A_BOLSILLO,
                "Recarga a caleta: " + bolsillo.getNombreBolsillo());

        return actualizado;
    }

    @Override
    @Transactional
    public Bolsillo retirar(Long idUsuario, Long idBolsillo, BigDecimal monto) {
        if (monto.compareTo(BigDecimal.ZERO) <= 0) throw new BusinessException("El monto debe ser positivo");

        Bolsillo bolsillo = obtenerBolsilloValidado(idUsuario, idBolsillo);
        Billetera billetera = bolsillo.getBilletera();

        if (bolsillo.getSaldo().compareTo(monto) < 0) {
            throw new BusinessException("No tienes suficiente saldo en esta caleta");
        }

        // Movimiento inverso
        bolsillo.setSaldo(bolsillo.getSaldo().subtract(monto)); // Resta de caleta
        billetera.setSaldo(billetera.getSaldo().add(monto));    // Suma a billetera

        billeteraRepository.save(billetera);
        Bolsillo actualizado = bolsilloRepository.save(bolsillo);

        registrarTransaccion(billetera, monto, TipoTransaccion.RETIRO_DE_BOLSILLO,
                "Retiro de caleta: " + bolsillo.getNombreBolsillo());

        return actualizado;
    }

    @Override
    @Transactional
    public void eliminarBolsillo(Long idUsuario, Long idBolsillo) {
        Bolsillo bolsillo = obtenerBolsilloValidado(idUsuario, idBolsillo);

        // Regla: No se puede eliminar si tiene plata
        if (bolsillo.getSaldo().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException("Debes retirar todo el dinero antes de cerrar la caleta.");
        }

        bolsillo.setActiva(false); // Soft Delete
        bolsilloRepository.save(bolsillo);
    }

    // --- Métodos Auxiliares ---

    private Bolsillo obtenerBolsilloValidado(Long idUsuario, Long idBolsillo) {
        Bolsillo bolsillo = bolsilloRepository.findById(idBolsillo)
                .orElseThrow(() -> new BusinessException("Caleta no encontrada"));

        // Seguridad: Verificar que la caleta pertenece al usuario que hace la petición
        if (!bolsillo.getBilletera().getCliente().getIdUsuario().equals(idUsuario)) {
            throw new BusinessException("No tienes permiso para acceder a esta caleta");
        }
        if (!bolsillo.getActiva()) {
            throw new BusinessException("Esta caleta ya está cerrada");
        }
        return bolsillo;
    }

    private void registrarTransaccion(Billetera billetera, BigDecimal monto, TipoTransaccion tipo, String descripcion) {
        Transaccion tx = Transaccion.builder()
                .billetera(billetera)
                .monto(monto)
                .tipo(tipo)
                .descripcion(descripcion)
                .estado("COMPLETADO")
                .fecha(LocalDateTime.now())
                .build();
        transaccionRepository.save(tx);
    }

    private BolsilloDTO mapToDTO(Bolsillo b) {
        // Calculo visual: Si tienes 100 y tasa 0.5%, ganas 0.5 al mes
        BigDecimal gananciaEstimada = b.getSaldo().multiply(b.getPorcentajeRendimiento())
                .setScale(2, RoundingMode.HALF_DOWN);

        return new BolsilloDTO(
                b.getIdBolsillo(),
                b.getNombreBolsillo(),
                b.getSaldo(),
                b.getMetaAhorro(),
                b.getPorcentajeRendimiento(),
                gananciaEstimada
        );
    }
}