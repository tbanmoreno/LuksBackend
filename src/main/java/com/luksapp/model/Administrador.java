package com.luksapp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Entity
@Table(name = "administrador")
@PrimaryKeyJoinColumn(name = "idUsuario")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Administrador extends Usuario {

    @Column(nullable = false, unique = true, length = 100)
    private String email; // Login ID del admin

    private LocalDateTime lastLogin;
}