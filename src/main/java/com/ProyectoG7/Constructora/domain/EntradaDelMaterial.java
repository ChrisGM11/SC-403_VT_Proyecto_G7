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
@Table(name = "entrada_material")
public class EntradaDelMaterial implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_entrada")
    private Long idEntrada;

    //al haber aqui una relacion con un dato de otra tabla se usa el many y joincolumn
    @ManyToOne
    @JoinColumn(name = "id_material")
    private Material material;

    @Column(name = "proveedor")
    private String proveedor;

    @Column(name = "cantidad")
    private Integer cantidad;

    @Column(name = "costo_total")
    private Double costoTotal;

    @Column(name = "fecha_entrada")
    private LocalDate fechaEntrada;
}
