package com.luksapp.repository;

import com.luksapp.model.AbonoPrestamo;
import com.luksapp.model.Convenio;
import com.luksapp.model.CuentaVinculada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CuentaVinculadaRepository extends JpaRepository<CuentaVinculada, Long> {
    // Buscar cuentas de un usuario
    java.util.List<CuentaVinculada> findByCliente_IdUsuario(Long idUsuario);
}