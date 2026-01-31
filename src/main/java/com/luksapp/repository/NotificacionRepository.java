package com.luksapp.repository;

import com.luksapp.model.Notificacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    // Contador para la "campanita" de la UI (Mensajes sin leer)
    long countByCliente_IdUsuarioAndLeidaFalse(Long idUsuario);

    // Bandeja de entrada ordenada por fecha
    List<Notificacion> findByCliente_IdUsuarioOrderByFechaEnvioDesc(Long idUsuario);
}