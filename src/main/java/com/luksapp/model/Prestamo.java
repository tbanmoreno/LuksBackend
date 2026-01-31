package com.luksapp.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.luksapp.model.enums.EstadoPrestamo;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore; // <--- AGREGAR ESTE IMPORT

@Entity
@Table(name = "prestamo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idPrestamo;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal montoPrincipal; // Lo que pidió prestado

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal saldoPendiente; // Lo que falta por pagar

    @Column(nullable = false, precision = 5, scale = 4)
    private BigDecimal tasaInteres; // Ej: 0.0220 (2.2%)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoPrestamo estado;

    private LocalDateTime fechaDesembolso;

    @Column(nullable = false)
    private Integer plazoMeses;

    // Relación con Cliente (Un cliente tiene muchos préstamos)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idUsuario", nullable = false)
    @JsonIgnoreProperties({"prestamos", "hibernateLazyInitializer", "handler"})
    private Cliente cliente;
}