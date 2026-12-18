package com.ProyectoG7.Constructora.repository;

import com.ProyectoG7.Constructora.domain.ObraPersonal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ObraPersonalRepository extends JpaRepository<ObraPersonal, Long> {

    List<ObraPersonal> findByObra_IdObra(Long idObra);
    List<ObraPersonal> findByUsuario_IdUsuario(Integer idUsuario);
}