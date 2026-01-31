package com.luksapp.service.impl;

import com.luksapp.dto.RegistroClienteDTO;
import com.luksapp.exception.BusinessException;
import com.luksapp.model.Cliente;
import com.luksapp.model.enums.KycStatus;
import com.luksapp.repository.ClienteRepository;
import com.luksapp.service.IBilleteraService;
import com.luksapp.service.IClienteService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder; // ✅ Importar esto
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements IClienteService {

    private final ClienteRepository clienteRepository;
    private final IBilleteraService billeteraService;
    private final PasswordEncoder passwordEncoder; // ✅ 1. Inyectamos el codificador

    @Override
    @Transactional
    public Cliente registrarCliente(RegistroClienteDTO dto) {
        // 1. Validaciones de unicidad
        if (clienteRepository.existsByTelefono(dto.telefono())) {
            throw new BusinessException("El teléfono ya está registrado.");
        }
        if (clienteRepository.existsByEmail(dto.email())) {
            throw new BusinessException("El email ya está registrado.");
        }

        // 2. Crear Entidad
        Cliente cliente = Cliente.builder()
                .nombreCompleto(dto.nombreCompleto())
                .telefono(dto.telefono())
                .email(dto.email())
                .passwordHash(passwordEncoder.encode(dto.password())) // ✅ 2. ¡ENCRIPTAR AQUÍ!
                .kycStatus(KycStatus.PENDIENTE)
                .build();

        // 3. Guardar Cliente
        Cliente clienteGuardado = clienteRepository.save(cliente);

        // 4. Regla de Negocio: Crear Billetera Automáticamente
        billeteraService.crearBilletera(clienteGuardado);

        return clienteGuardado;
    }

    @Override
    public Cliente obtenerPorTelefono(String telefono) {
        return clienteRepository.findByTelefono(telefono)
                .orElseThrow(() -> new BusinessException("Cliente no encontrado con teléfono: " + telefono));
    }
}