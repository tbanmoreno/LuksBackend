package com.luksapp.service.impl;

import com.luksapp.dto.BilleteraDTO;
import com.luksapp.dto.TransferenciaDTO;
import com.luksapp.exception.BusinessException;
import com.luksapp.model.Billetera;
import com.luksapp.model.Cliente;
import com.luksapp.model.Transaccion;
import com.luksapp.model.enums.EstadoBilletera;
import com.luksapp.model.enums.TipoTransaccion;
import com.luksapp.repository.BilleteraRepository;
import com.luksapp.repository.ClienteRepository;
import com.luksapp.repository.TransaccionRepository;
import com.luksapp.service.IBilleteraService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List; // ✅ Importante

@Service
@RequiredArgsConstructor
public class BilleteraServiceImpl implements IBilleteraService {

    private final BilleteraRepository billeteraRepository;
    private final TransaccionRepository transaccionRepository;
    private final ClienteRepository clienteRepository;

    @Override
    @Transactional
    public void crearBilletera(Cliente cliente) {
        Billetera billetera = Billetera.builder()
                .cliente(cliente)
                .saldo(BigDecimal.ZERO)
                .moneda("COP")
                .estado(EstadoBilletera.ACTIVA)
                .build();
        billeteraRepository.save(billetera);
    }

    @Override
    public BilleteraDTO consultarSaldo(Long idUsuario) {
        Billetera billetera = billeteraRepository.findByCliente_IdUsuario(idUsuario)
                .orElseThrow(() -> new BusinessException("Billetera no encontrada para usuario ID: " + idUsuario));

        return new BilleteraDTO(
                billetera.getIdBilletera(),
                billetera.getCliente().getIdUsuario(), // ✅ AQUI PASAMOS EL ID
                billetera.getSaldo(),
                billetera.getMoneda(),
                billetera.getEstado().name(),
                billetera.getCliente().getNombreCompleto()

        );
    }

    @Override
    public BilleteraDTO consultarSaldoPorToken(String telefono) {
        Billetera billetera = obtenerPorUsuario(telefono);
        return new BilleteraDTO(
                billetera.getIdBilletera(),
                billetera.getCliente().getIdUsuario(), // ✅ AQUI PASAMOS EL ID
                billetera.getSaldo(),
                billetera.getMoneda(),
                billetera.getEstado().name(),
                billetera.getCliente().getNombreCompleto()
        );
    }

    @Override
    @Transactional
    public Transaccion recargar(Long idUsuario, BigDecimal monto) {
        if (monto.compareTo(BigDecimal.ZERO) <= 0) throw new BusinessException("El monto debe ser positivo");

        Billetera billetera = billeteraRepository.findByCliente_IdUsuario(idUsuario)
                .orElseThrow(() -> new BusinessException("Billetera no encontrada"));

        billetera.setSaldo(billetera.getSaldo().add(monto));
        billeteraRepository.save(billetera);

        return registrarTransaccion(billetera, monto, TipoTransaccion.RECARGA, "Recarga de saldo", "COMPLETADO");
    }

    @Override
    @Transactional
    public Transaccion transferir(TransferenciaDTO dto) {
        if (dto.idUsuarioOrigen().equals(dto.telefonoDestino())) {
            throw new BusinessException("No puedes transferirte a ti mismo");
        }

        Billetera origen = billeteraRepository.findByCliente_IdUsuario(dto.idUsuarioOrigen())
                .orElseThrow(() -> new BusinessException("Billetera origen no encontrada"));

        Cliente clienteDestino = clienteRepository.findByTelefono(dto.telefonoDestino())
                .orElseThrow(() -> new BusinessException("El destinatario no existe"));

        Billetera destino = billeteraRepository.findByCliente_IdUsuario(clienteDestino.getIdUsuario())
                .orElseThrow(() -> new BusinessException("El destinatario no tiene billetera activa"));

        if (origen.getSaldo().compareTo(dto.monto()) < 0) {
            throw new BusinessException("Saldo insuficiente");
        }
        if (origen.getEstado() != EstadoBilletera.ACTIVA || destino.getEstado() != EstadoBilletera.ACTIVA) {
            throw new BusinessException("Una de las billeteras no está activa");
        }

        origen.setSaldo(origen.getSaldo().subtract(dto.monto()));
        destino.setSaldo(destino.getSaldo().add(dto.monto()));

        billeteraRepository.save(origen);
        billeteraRepository.save(destino);

        registrarTransaccion(origen, dto.monto().negate(), TipoTransaccion.P2P_ENVIAR,
                "Envío a " + clienteDestino.getNombreCompleto(), "COMPLETADO");

        return registrarTransaccion(destino, dto.monto(), TipoTransaccion.P2P_RECIBIR,
                "Recibido de " + origen.getCliente().getNombreCompleto(), "COMPLETADO");
    }

    // ✅ IMPLEMENTACIÓN DEL MÉTODO FALTANTE PARA HISTORIAL
    @Override
    public List<Transaccion> listarMovimientos(String telefono) {
        Billetera billetera = obtenerPorUsuario(telefono);
        // Usamos el método que trae TODO el historial ordenado
        return transaccionRepository.findByBilletera_IdBilleteraOrderByFechaDesc(billetera.getIdBilletera());
    }

    private Transaccion registrarTransaccion(Billetera billetera, BigDecimal monto, TipoTransaccion tipo, String desc, String estado) {
        Transaccion tx = Transaccion.builder()
                .billetera(billetera)
                .monto(monto)
                .tipo(tipo)
                .descripcion(desc)
                .estado(estado)
                .fecha(LocalDateTime.now())
                .build();
        return transaccionRepository.save(tx);
    }

    @Override
    public Billetera obtenerPorUsuario(String identificador) {
        Cliente cliente = clienteRepository.findByTelefono(identificador)
                .orElseThrow(() -> new BusinessException("Cliente no encontrado con teléfono: " + identificador));

        return billeteraRepository.findByCliente_IdUsuario(cliente.getIdUsuario())
                .orElseThrow(() -> new BusinessException("El usuario no tiene billetera activa"));
    }

    @Override
    public String obtenerNombreDestinatario(String telefono) {
        Cliente cliente = clienteRepository.findByTelefono(telefono)
                .orElseThrow(() -> new BusinessException("El número no existe en LuksApp"));
        return cliente.getNombreCompleto(); // Asumiendo que Cliente tiene getNombreCompleto()
        // Si no tienes getNombreCompleto, usa: return cliente.getUsuario().getNombreCompleto();
    }
}