package com.ProyectoG7.Constructora.domain;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "obra_personal")
public class ObraPersonal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_asignacion")
    private Long idAsignacion;

    @ManyToOne
    @JoinColumn(name = "id_obra")
    private Obra obra;

    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;
}