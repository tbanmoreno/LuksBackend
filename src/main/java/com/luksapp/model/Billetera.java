package com.luksapp.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.luksapp.model.enums.EstadoBilletera;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnore; // <--- IMPORTANTE

import java.math.BigDecimal;

@Entity
@Table(name = "billetera")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Billetera {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idBilletera;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal saldo; // ¡Siempre BigDecimal!

    @Column(length = 3, columnDefinition = "VARCHAR(3) DEFAULT 'COP'")
    private String moneda;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoBilletera estado;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idUsuario", nullable = false, unique = true)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Cliente cliente;
}