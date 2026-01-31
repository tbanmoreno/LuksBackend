package com.luksapp.repository;

import com.luksapp.model.AbonoPrestamo;
import com.luksapp.model.Convenio;
import com.luksapp.model.CuentaVinculada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ConvenioRepository extends JpaRepository<Convenio, Long> {
    // Búsqueda por categoría
}