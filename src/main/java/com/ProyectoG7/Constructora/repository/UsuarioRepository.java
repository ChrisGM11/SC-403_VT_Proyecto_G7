package com.ProyectoG7.Constructora.repository;

import com.ProyectoG7.Constructora.domain.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByCorreo(String correo);

    Optional<Usuario> findByResetToken(String resetToken);
}
