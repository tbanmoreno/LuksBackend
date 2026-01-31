package com.luksapp.controller;

import com.luksapp.model.Transaccion;
import com.luksapp.service.IBilleteraService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transacciones") // ✅ Ruta dedicada
@RequiredArgsConstructor
public class TransaccionController {

    // Usamos IBilleteraService si ahí centralizaste la lógica,
    // o ITransaccionService si lo separaste. Usaré BilleteraService por continuidad.
    private final IBilleteraService billeteraService;

    @GetMapping("/historial")
    public ResponseEntity<List<Transaccion>> verHistorial(Authentication authentication) {
        // 1. Obtener usuario del token
        String telefono = authentication.getName();

        // 2. Necesitamos un método en el servicio que busque por telefono o ID
        // Supuesto: billeteraService.listarMovimientos(telefono);
        return ResponseEntity.ok(billeteraService.listarMovimientos(telefono));
    }
}