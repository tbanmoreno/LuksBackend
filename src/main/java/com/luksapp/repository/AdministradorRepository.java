package com.luksapp.repository;

import com.luksapp.model.Administrador;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdministradorRepository extends JpaRepository<Administrador, Long> {

    // Login para el back-office
    Optional<Administrador> findByEmail(String email);
}