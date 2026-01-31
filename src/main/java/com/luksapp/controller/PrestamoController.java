package com.luksapp.controller;

import com.luksapp.dto.SolicitudPrestamoDTO;
import com.luksapp.model.AbonoPrestamo;
import com.luksapp.model.Prestamo;
import com.luksapp.service.IPrestamoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication; // Para sacar el ID del token
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/prestamos")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class PrestamoController {

    private final IPrestamoService prestamoService;
    // Si tienes un userService para obtener ID por token, úsalo aquí.
    // Por simplicidad en este ejemplo, asumo que el DTO trae el ID o lo sacamos del token.

    @PostMapping("/solicitar")
    public ResponseEntity<Prestamo> solicitar(@Valid @RequestBody SolicitudPrestamoDTO dto) {
        return ResponseEntity.ok(prestamoService.solicitar(dto));
    }

    // Endpoint administrativo o automático para aprobar
    @PostMapping("/{idPrestamo}/desembolsar")
    public ResponseEntity<Prestamo> desembolsar(@PathVariable Long idPrestamo) {
        return ResponseEntity.ok(prestamoService.desembolsar(idPrestamo));
    }

    @PostMapping("/pagar")
    public ResponseEntity<AbonoPrestamo> pagarCuota(@RequestBody Map<String, Object> payload) {
        Long idPrestamo = Long.valueOf(payload.get("idPrestamo").toString());
        BigDecimal monto = new BigDecimal(payload.get("monto").toString());
        return ResponseEntity.ok(prestamoService.pagarCuota(idPrestamo, monto));
    }

    // Lista para el Frontend
    @GetMapping("/mis-prestamos/{idUsuario}")
    public ResponseEntity<List<Prestamo>> misPrestamos(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(prestamoService.obtenerPrestamosActivos(idUsuario));
    }

    @GetMapping("/pendientes")
    public ResponseEntity<List<Prestamo>> listarPendientes() {
        return ResponseEntity.ok(prestamoService.obtenerPendientes());
    }

    @PostMapping("/{idPrestamo}/rechazar")
    public ResponseEntity<Map<String, String>> rechazar(@PathVariable Long idPrestamo) { // Cambiamos Void por Map
        prestamoService.rechazar(idPrestamo);

        // CORRECCIÓN: Devolvemos un JSON real {"mensaje": "..."}
        return ResponseEntity.ok(Map.of("mensaje", "Solicitud rechazada exitosamente"));
    }
}