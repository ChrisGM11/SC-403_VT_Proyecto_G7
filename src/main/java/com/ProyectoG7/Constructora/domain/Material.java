package com.ProyectoG7.Constructora.domain;

import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "material")
public class Material implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_material")
    private Long idMaterial;

    private String codigo;
    private String nombre;
    private String unidad;
    
    @Column(name = "precio_referencia")
    private double precioReferencia;
    
    @Column(name = "cantidad_disponible")
    private int cantidadDisponible;
    
    @Column(name = "existencia_minima")
    private int existenciaMinima;
    
    @Column(name = "ruta_imagen")
    private String rutaImagen;

    public Material() {
    }

    // HU-11: Validación para que la existencia nunca sea negativa
    @PrePersist
    @PreUpdate
    public void validarStock() {
        if (this.cantidadDisponible < 0) {
            this.cantidadDisponible = 0;
        }
    }

    // Getters y Setters
    public Long getIdMaterial() { return idMaterial; }
    public void setIdMaterial(Long idMaterial) { this.idMaterial = idMaterial; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUnidad() { return unidad; }
    public void setUnidad(String unidad) { this.unidad = unidad; }

    public double getPrecioReferencia() { return precioReferencia; }
    public void setPrecioReferencia(double precioReferencia) { this.precioReferencia = precioReferencia; }

    public int getCantidadDisponible() { return cantidadDisponible; }
    public void setCantidadDisponible(int cantidadDisponible) { this.cantidadDisponible = cantidadDisponible; }

    public int getExistenciaMinima() { return existenciaMinima; }
    public void setExistenciaMinima(int existenciaMinima) { this.existenciaMinima = existenciaMinima; }

    public String getRutaImagen() { return rutaImagen; }
    public void setRutaImagen(String rutaImagen) { this.rutaImagen = rutaImagen; }
}
