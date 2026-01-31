package com.luksapp.repository;

import com.luksapp.model.Transaccion;
import com.luksapp.model.enums.TipoTransaccion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransaccionRepository extends JpaRepository<Transaccion, Long> {

    // ... (Tus métodos existentes: findTop10, findByBilletera, etc.) ...

    // Método existente que ya tenías:
    List<Transaccion> findByBilletera_IdBilleteraOrderByFechaDesc(Long idBilletera);

    // ... (Otros métodos existentes) ...

    // ✅ NUEVO: Para auditoría global (Ver todo lo que pasa en el banco)
    // Nota: En un sistema real masivo, esto llevaría paginación (Pageable).
    List<Transaccion> findAllByOrderByFechaDesc();
}