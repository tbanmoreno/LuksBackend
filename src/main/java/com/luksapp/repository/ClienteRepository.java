package com.luksapp.repository;

import com.luksapp.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    // Método vital para el Login tipo Nequi
    Optional<Cliente> findByTelefono(String telefono);

    // Validaciones de registro
    boolean existsByTelefono(String telefono);
    boolean existsByEmail(String email);
}