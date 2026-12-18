package com.ProyectoG7.Constructora.domain;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "clientes")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idCliente;

    private String nombre;

    @Column(unique = true)
    private String identificacion;

    @Column(nullable = false)
    private Boolean activo = true;

    private String telefono;
    private String correo;
    private String direccion;

    @OneToOne
    @JoinColumn(name = "id_usuario", unique = true)
    private Usuario usuario;
}
