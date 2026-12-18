package com.ProyectoG7.Constructora.repository;

import com.ProyectoG7.Constructora.domain.AvanceObra;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AvanceObraRepository extends JpaRepository<AvanceObra, Long> {

    List<AvanceObra> findByObra_IdObraOrderByFechaRegistroDesc(Long idObra);
}