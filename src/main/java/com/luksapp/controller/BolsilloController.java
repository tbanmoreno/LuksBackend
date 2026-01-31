package com.luksapp.controller;

import com.luksapp.dto.BolsilloDTO;
import com.luksapp.dto.CrearBolsilloDTO;
import com.luksapp.dto.MovimientoBolsilloDTO;
import com.luksapp.model.Bolsillo;
import com.luksapp.service.IBolsilloService;
import com.luksapp.service.IBilleteraService; // Para obtener el ID por teléfono
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/caletas")
@RequiredArgsConstructor
public class BolsilloController {

    private final IBolsilloService bolsilloService;
    private final IBilleteraService billeteraService; // Helper para sacar ID del usuario

    // Helper privado para obtener ID del usuario autenticado
    private Long obtenerIdUsuario(Authentication auth) {
        String telefono = auth.getName();
        return billeteraService.obtenerPorUsuario(telefono).getCliente().getIdUsuario();
    }

    @PostMapping
    public ResponseEntity<Bolsillo> crear(@Valid @RequestBody CrearBolsilloDTO dto, Authentication auth) {
        Long idUsuario = obtenerIdUsuario(auth);
        return ResponseEntity.ok(bolsilloService.crearBolsillo(idUsuario, dto));
    }

    @GetMapping
    public ResponseEntity<List<BolsilloDTO>> listar(Authentication auth) {
        Long idUsuario = obtenerIdUsuario(auth);
        return ResponseEntity.ok(bolsilloService.listarBolsillos(idUsuario));
    }

    @PostMapping("/{idBolsillo}/recargar")
    public ResponseEntity<Bolsillo> recargar(
            @PathVariable Long idBolsillo,
            @Valid @RequestBody MovimientoBolsilloDTO dto,
            Authentication auth) {
        Long idUsuario = obtenerIdUsuario(auth);
        return ResponseEntity.ok(bolsilloService.recargar(idUsuario, idBolsillo, dto.monto()));
    }

    @PostMapping("/{idBolsillo}/retirar")
    public ResponseEntity<Bolsillo> retirar(
            @PathVariable Long idBolsillo,
            @Valid @RequestBody MovimientoBolsilloDTO dto,
            Authentication auth) {
        Long idUsuario = obtenerIdUsuario(auth);
        return ResponseEntity.ok(bolsilloService.retirar(idUsuario, idBolsillo, dto.monto()));
    }

    @DeleteMapping("/{idBolsillo}")
    public ResponseEntity<Map<String, String>> eliminar(@PathVariable Long idBolsillo, Authentication auth) {
        Long idUsuario = obtenerIdUsuario(auth);
        bolsilloService.eliminarBolsillo(idUsuario, idBolsillo);
        return ResponseEntity.ok(Map.of("mensaje", "Caleta cerrada exitosamente"));
    }
}