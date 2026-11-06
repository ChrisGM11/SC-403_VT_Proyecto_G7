package com.ProyectoG7.Constructora.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "obras")
public class Obra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idObra;

    private String nombre;
    private String ubicacion;
    private LocalDate fechaInicio;
    private LocalDate fechaFinEstimada;
    private String estado;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal presupuesto;

    @Column(nullable = false)
    private String ingeniero;

    @ManyToOne
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;
}
