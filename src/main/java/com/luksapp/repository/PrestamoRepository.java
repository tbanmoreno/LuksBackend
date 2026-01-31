package com.luksapp.repository;

import com.luksapp.model.Prestamo;
import com.luksapp.model.enums.EstadoPrestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; // Importar
import org.springframework.data.repository.query.Param; // Importar
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    List<Prestamo> findByEstado(EstadoPrestamo estado);

    List<Prestamo> findByCliente_IdUsuarioAndEstado(Long idUsuario, EstadoPrestamo estado);

    List<Prestamo> findByCliente_IdUsuario(Long idUsuario);

    // ✅ NUEVO: Contar préstamos por estado
    long countByEstado(EstadoPrestamo estado);

    // ✅ NUEVO: Sumar cuánto dinero nos deben (Cartera)
    @Query("SELECT COALESCE(SUM(p.saldoPendiente), 0) FROM Prestamo p WHERE p.estado = :estado")
    BigDecimal sumarCarteraPorEstado(@Param("estado") EstadoPrestamo estado);

    @Query("SELECT SUM(p.saldoPendiente) FROM Prestamo p WHERE p.estado IN ('ACTIVO', 'INCUMPLIMIENTO')")
    BigDecimal sumarCarteraTotal();
}