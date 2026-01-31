package com.luksapp.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bolsillo")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Bolsillo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idBolsillo;

    @Column(nullable = false, length = 50)
    private String nombreBolsillo;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal saldo;

    // ✅ NUEVO: Meta para mostrar barra de progreso en el Frontend
    @Column(precision = 19, scale = 2)
    private BigDecimal metaAhorro;

    // ✅ NUEVO: Para calcular cuánto ganará (Ej: 0.005 para 0.5%)
    @Column(precision = 5, scale = 4)
    private BigDecimal porcentajeRendimiento;

    // ✅ NUEVO: Soft Delete (Para no borrar historial si el usuario la cierra)
    @Column(columnDefinition = "BOOLEAN DEFAULT TRUE")
    private Boolean activa;

    // ✅ NUEVO: Fechas de auditoría y cálculo
    @Column(updatable = false)
    private LocalDateTime fechaCreacion;

    private LocalDateTime fechaUltimoCalculoInteres;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idBilletera", nullable = false)
    private Billetera billetera;

    @PrePersist
    protected void onCreate() {
        if (this.fechaCreacion == null) this.fechaCreacion = LocalDateTime.now();
        if (this.saldo == null) this.saldo = BigDecimal.ZERO;
        if (this.activa == null) this.activa = true;
        // Rendimiento por defecto del 0.5% mensual si no se especifica
        if (this.porcentajeRendimiento == null) this.porcentajeRendimiento = new BigDecimal("0.0050");
    }
}