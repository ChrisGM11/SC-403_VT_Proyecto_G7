package com.ProyectoG7.Constructora.repository;

import com.ProyectoG7.Constructora.domain.SolicitarMaterial;
import java.time.LocalDate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SolicitarMaterialRepository extends JpaRepository<SolicitarMaterial, Long> {

    // cumplir la historia 13 solicitudes por estado (por ejemplo "PENDIENTE")
    List<SolicitarMaterial> findByEstado(String estado);

    // cumplir con la historia 20 reporte de materisles despachados por obra en un rango de fechas
    List<SolicitarMaterial> findByObraIdObraAndEstadoAndFechaSolicitudBetween(
            Long idObra, String estado, LocalDate fechaInicio, LocalDate fechaFin);

    // cumplir conl a historia 20 ver todas las obras juntas en un rango de fechas de ser necesario
    List<SolicitarMaterial> findByEstadoAndFechaSolicitudBetween(
            String estado, LocalDate fechaInicio, LocalDate fechaFin);
}
