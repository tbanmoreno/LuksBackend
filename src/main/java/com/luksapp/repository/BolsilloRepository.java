package com.luksapp.repository;

import com.luksapp.model.Bolsillo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query; // Importar
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface BolsilloRepository extends JpaRepository<Bolsillo, Long> {

    List<Bolsillo> findByBilletera_IdBilletera(Long idBilletera);
    List<Bolsillo> findByBilletera_IdBilleteraAndActivaTrue(Long idBilletera);

    // ✅ NUEVO: Cuenta cuántas caletas están abiertas en todo el sistema
    long countByActivaTrue();

    // ✅ NUEVO: Suma el saldo de TODAS las caletas activas (Captación de Ahorros)
    @Query("SELECT COALESCE(SUM(b.saldo), 0) FROM Bolsillo b WHERE b.activa = true")
    BigDecimal sumarSaldoTotalBolsillos();
}