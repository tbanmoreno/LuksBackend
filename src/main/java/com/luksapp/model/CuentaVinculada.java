package com.luksapp.model;

import com.luksapp.model.enums.TipoCuenta;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "cuentaVinculada")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuentaVinculada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCuenta;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoCuenta tipoCuenta;

    @Column(nullable = false, length = 50)
    private String nombreBanco;

    @Column(nullable = false, length = 20)
    private String numeroEnmascarado; // Guardar solo "****1234"

    private String tokenPasarela; // Token seguro para no guardar el PAN real

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idUsuario", nullable = false)
    private Cliente cliente;
}