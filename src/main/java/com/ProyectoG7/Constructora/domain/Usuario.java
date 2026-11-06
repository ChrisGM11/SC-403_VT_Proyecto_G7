package com.ProyectoG7.Constructora.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "usuarios")
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer idUsuario;

    @Column(length = 50, nullable = false)
    @NotBlank
    @Size(max = 50)
    private String nombre;

    @Column(length = 100, nullable = false, unique = true)
    @NotBlank
    @Email
    @Size(max = 100)
    private String correo;

    @Column(length = 255, nullable = false)
    @NotBlank
    private String contrasena;

    @Column(length = 1024)
    @Size(max = 1024)
    private String rutaImagen;

    @Column(name = "estado", nullable = false)
    private boolean activo;

    @ManyToOne
    @JoinColumn(name = "rol_id")
    private Rol rol;
}
