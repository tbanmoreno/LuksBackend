package com.luksapp.repository;

import com.luksapp.model.Billetera;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; // Importar
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface BilleteraRepository extends JpaRepository<Billetera, Long> {

    Optional<Billetera> findByCliente_IdUsuario(Long idUsuario);

    // ✅ NUEVO: Suma el saldo de TODAS las billeteras del sistema
    // COALESCE asegura que si no hay billeteras, devuelva 0 en vez de null
    @Query("SELECT COALESCE(SUM(b.saldo), 0) FROM Billetera b")
    BigDecimal sumarSaldoTotalGlobal();
}