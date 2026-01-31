package com.luksapp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "abono_prestamo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AbonoPrestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAbono;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal montoTotal; // Lo que pagó el usuario (ej: 50.000)

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal capitalAplicado; // Cuánto redujo la deuda real

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal interesAplicado; // Cuánto fue ganancia del banco

    private LocalDateTime fechaPago;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idPrestamo", nullable = false)
    private Prestamo prestamo;

    @PrePersist
    protected void onCreate() {
        this.fechaPago = LocalDateTime.now();
    }
}