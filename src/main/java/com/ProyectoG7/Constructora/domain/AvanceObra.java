package com.ProyectoG7.Constructora.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Entity
@Table(name = "avance_obra")
public class AvanceObra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_avance")
    private Long idAvance;

    @ManyToOne
    @JoinColumn(name = "id_obra")
    private Obra obra;

    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Column(length = 500, nullable = false)
    private String descripcion;

    private Integer porcentaje;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro;

    @Column(name = "ruta_imagen", length = 500)
    private String rutaImagen;
}