package com.ProyectoG7.Constructora.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
import lombok.Data;

/**
 *
 * @author chrit
 */
@Data
@Entity
@Table(name = "solicitud_material")
public class SolicitarMaterial implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_solicitud")
    private Long idSolicitud;

    @ManyToOne
    @JoinColumn(name = "id_obra")
    private Obra obra;

    @ManyToOne
    @JoinColumn(name = "id_material")
    private Material material;

    private Integer cantidad;

    @Column(name = "costo_unitario")
    private Double costoUnitario;

    @Column(name = "fecha_solicitud")
    private LocalDate fechaSolicitud;

    private String estado; // los estados aceptados seran "pendiente", "despachads", "rechazada"

    private String observaciones;

    // metodo para calcular el costo total en el reporte como pide la historia 20
    public Double getCostoTotal() {
        if (cantidad != null && costoUnitario != null) {
            return cantidad * costoUnitario;
        }
        return 0.0;
    }
}

