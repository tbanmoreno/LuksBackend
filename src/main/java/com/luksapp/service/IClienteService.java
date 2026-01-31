package com.luksapp.service;

import com.luksapp.dto.RegistroClienteDTO;
import com.luksapp.model.Cliente;

public interface IClienteService {
    // Registra un cliente y crea su billetera automáticamente
    Cliente registrarCliente(RegistroClienteDTO dto);

    // Busca cliente por teléfono (Login)
    Cliente obtenerPorTelefono(String telefono);
}