package com.luksapp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "convenio")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Convenio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idConvenio;

    @Column(nullable = false, length = 100)
    private String nombreEmpresa;

    @Column(length = 50)
    private String categoria;

    @Column(columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean requiereReferencia;
}