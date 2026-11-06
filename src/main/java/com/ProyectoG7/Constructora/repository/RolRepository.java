package com.ProyectoG7.Constructora.repository;

import com.ProyectoG7.Constructora.domain.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RolRepository extends JpaRepository<Rol, Integer> {
}
