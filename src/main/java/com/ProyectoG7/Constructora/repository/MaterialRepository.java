package com.ProyectoG7.Constructora.repository;

import com.ProyectoG7.Constructora.domain.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface MaterialRepository extends JpaRepository<Material, Long> {
    
    // HU-15: Consulta para obtener materiales que están por debajo de su existencia mínima
    @Query("SELECT m FROM Material m WHERE m.cantidadDisponible < m.existenciaMinima")
    List<Material> findMaterialesBajoMinimo();
}
