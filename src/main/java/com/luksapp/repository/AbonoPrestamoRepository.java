package com.luksapp.repository;

import com.luksapp.model.AbonoPrestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AbonoPrestamoRepository extends JpaRepository<AbonoPrestamo, Long> {
    List<AbonoPrestamo> findByPrestamo_IdPrestamo(Long idPrestamo);
}