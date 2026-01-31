package com.luksapp.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.luksapp.model.enums.TipoTransaccion;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "transaccion")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idTransaccion;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal monto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoTransaccion tipo;

    // Estado simplificado (PENDIENTE, COMPLETADO, ETC) - Asumimos un String o Enum simple
    // Para simplificar según el SQL v4, usaremos String o un Enum si lo definimos.
    // Usaré un String hardcodeado por ahora o el Enum si lo prefieres estricto.
    @Column(length = 20)
    private String estado; // "COMPLETADO", "FALLIDO"

    @Column(columnDefinition = "TIMESTAMP DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime fecha;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idBilletera", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Billetera billetera;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idConvenio", nullable = true) // Opcional
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Convenio convenio;

    @PrePersist
    protected void onCreate() {
        if (this.fecha == null) this.fecha = LocalDateTime.now();
        if (this.estado == null) this.estado = "PENDIENTE";
    }
}