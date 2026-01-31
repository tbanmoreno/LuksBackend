package com.luksapp.service;

import com.luksapp.dto.BolsilloDTO;
import com.luksapp.dto.CrearBolsilloDTO;
import com.luksapp.model.Bolsillo;
import java.math.BigDecimal;
import java.util.List;

public interface IBolsilloService {
    Bolsillo crearBolsillo(Long idUsuario, CrearBolsilloDTO dto);
    List<BolsilloDTO> listarBolsillos(Long idUsuario);
    Bolsillo recargar(Long idUsuario, Long idBolsillo, BigDecimal monto);
    Bolsillo retirar(Long idUsuario, Long idBolsillo, BigDecimal monto);
    void eliminarBolsillo(Long idUsuario, Long idBolsillo); // Soft delete
}