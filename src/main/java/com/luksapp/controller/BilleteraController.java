package com.luksapp.controller;

import com.luksapp.dto.BilleteraDTO;
import com.luksapp.dto.TransferenciaDTO;
import com.luksapp.model.Transaccion;
import com.luksapp.service.IBilleteraService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/billeteras")
@RequiredArgsConstructor
public class BilleteraController {

    private final IBilleteraService billeteraService;

    @GetMapping("/saldo")
    public ResponseEntity<BilleteraDTO> obtenerMiSaldo(Authentication authentication) {
        String telefono = authentication.getName();
        return ResponseEntity.ok(billeteraService.consultarSaldoPorToken(telefono));
    }

    @PostMapping("/recargar")
    public ResponseEntity<Transaccion> recargar(@RequestBody Map<String, Object> payload, Authentication authentication) {
        String telefono = authentication.getName();
        var billetera = billeteraService.obtenerPorUsuario(telefono);
        Long idUsuario = billetera.getCliente().getIdUsuario();
        BigDecimal monto = new BigDecimal(payload.get("monto").toString());
        return ResponseEntity.ok(billeteraService.recargar(idUsuario, monto));
    }

    // ✅ MÉTODO CORREGIDO Y SEGURO
    @PostMapping("/transferir")
    public ResponseEntity<Transaccion> transferir(
            @RequestBody Map<String, Object> payload,
            Authentication authentication) {

        // 1. Identificar al usuario que llama (Origen) desde el Token
        String telefonoOrigen = authentication.getName();
        var billeteraOrigen = billeteraService.obtenerPorUsuario(telefonoOrigen);
        Long idOrigen = billeteraOrigen.getCliente().getIdUsuario();

        // 2. Extraer datos del Body (sin confiar en un ID externo)
        String telefonoDestino = payload.get("telefonoDestino").toString();
        BigDecimal monto = new BigDecimal(payload.get("monto").toString());
        // Manejo seguro del mensaje opcional
        String mensaje = payload.containsKey("mensaje") ? payload.get("mensaje").toString() : "Transferencia P2P";

        // 3. Construir el DTO interno seguro
        TransferenciaDTO dtoSeguro = new TransferenciaDTO(
                idOrigen,         // ID inyectado por el sistema (Seguro)
                telefonoDestino,
                monto,
                mensaje
        );

        return ResponseEntity.ok(billeteraService.transferir(dtoSeguro));
    }

    @GetMapping("/validar/{telefono}")
    public ResponseEntity<Map<String, String>> validarDestinatario(@PathVariable String telefono) {
        String nombre = billeteraService.obtenerNombreDestinatario(telefono);
        return ResponseEntity.ok(Map.of("nombre", nombre));
    }
}