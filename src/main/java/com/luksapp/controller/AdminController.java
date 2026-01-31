package com.luksapp.controller;

import com.luksapp.dto.AdminStatsDTO;
import com.luksapp.dto.ClienteResumenDTO;
import com.luksapp.model.Prestamo;
import com.luksapp.model.Transaccion;
import com.luksapp.service.IAdminService;
import com.luksapp.service.IPrestamoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map; // Importante para devolver JSON en el rechazo

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AdminController {

    private final IPrestamoService prestamoService;
    private final IAdminService adminService;

    // --- DASHBOARD & AUDITORÍA ---

    @GetMapping("/stats")
    public ResponseEntity<AdminStatsDTO> obtenerEstadisticas() {
        return ResponseEntity.ok(adminService.obtenerEstadisticasGenerales());
    }

    @GetMapping("/transacciones-globales")
    public ResponseEntity<List<Transaccion>> verAuditoriaGlobal() {
        return ResponseEntity.ok(adminService.listarTransaccionesGlobales());
    }

    @GetMapping("/transacciones-usuario/{idUsuario}")
    public ResponseEntity<List<Transaccion>> verAuditoriaUsuario(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(adminService.listarTransaccionesPorUsuario(idUsuario));
    }

    // --- GESTIÓN DE PRÉSTAMOS ---

    @GetMapping("/prestamos-pendientes")
    public ResponseEntity<List<Prestamo>> obtenerSolicitudesPendientes() {
        List<Prestamo> pendientes = prestamoService.obtenerPendientes();
        if (pendientes.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(pendientes);
    }

    @PostMapping("/aprobar-prestamo/{idPrestamo}")
    public ResponseEntity<Prestamo> aprobarPrestamo(@PathVariable Long idPrestamo) {
        Prestamo prestamoAprobado = prestamoService.desembolsar(idPrestamo);
        return ResponseEntity.ok(prestamoAprobado);
    }

    // ✅ ESTE ES EL MÉTODO QUE TE FALTABA O ESTABA MAL ESCRITO
    @PostMapping("/rechazar-prestamo/{idPrestamo}")
    public ResponseEntity<Map<String, String>> rechazarPrestamo(@PathVariable Long idPrestamo) {
        prestamoService.rechazar(idPrestamo);
        // Devolvemos un JSON válido para que el frontend no falle al parsear
        return ResponseEntity.ok(Map.of("mensaje", "Préstamo rechazado correctamente"));
    }

    // --- GESTIÓN DE USUARIOS ---

    @GetMapping("/clientes")
    public ResponseEntity<List<ClienteResumenDTO>> listarClientes() {
        return ResponseEntity.ok(adminService.listarClientes());
    }

    @PostMapping("/toggle-billetera/{idUsuario}")
    public ResponseEntity<Map<String, String>> alternarEstadoBilletera(@PathVariable Long idUsuario) {
        adminService.toggleBloqueoBilletera(idUsuario);
        return ResponseEntity.ok(Map.of("mensaje", "Estado de billetera actualizado correctamente"));
    }

}