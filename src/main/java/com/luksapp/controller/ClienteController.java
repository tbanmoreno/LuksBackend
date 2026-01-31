package com.luksapp.controller;

import com.luksapp.dto.RegistroClienteDTO;
import com.luksapp.model.Cliente;
import com.luksapp.service.IClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "*") // <--- MEJORA CRÍTICA: Permite conexión desde el Frontend
@RequiredArgsConstructor
public class ClienteController {

    private final IClienteService clienteService;

    // Endpoint: POST /api/clientes/registro
    @PostMapping("/registro")
    public ResponseEntity<Cliente> registrar(@Valid @RequestBody RegistroClienteDTO dto) {
        Cliente nuevoCliente = clienteService.registrarCliente(dto);
        return ResponseEntity.ok(nuevoCliente);
    }

    // Endpoint: GET /api/clientes/buscar?telefono=3001234567
    @GetMapping("/buscar")
    public ResponseEntity<Cliente> obtenerPorTelefono(@RequestParam String telefono) {
        return ResponseEntity.ok(clienteService.obtenerPorTelefono(telefono));
    }
}