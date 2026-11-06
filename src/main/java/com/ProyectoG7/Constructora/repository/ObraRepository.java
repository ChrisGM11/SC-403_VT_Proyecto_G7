package com.ProyectoG7.Constructora.repository;

import com.ProyectoG7.Constructora.domain.Obra;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ObraRepository extends JpaRepository<Obra, Long> {

    boolean existsByCliente_IdCliente(Long idCliente);

}
