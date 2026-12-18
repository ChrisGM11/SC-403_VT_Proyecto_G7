package com.ProyectoG7.Constructora.repository;

import com.ProyectoG7.Constructora.domain.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    // Consulta derivada útil para el inicio de sesión en la historia 1
    Optional<Usuario> findByCorreo(String correo);

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByCorreo(String correo);

    Optional<Usuario> findByResetToken(String resetToken);
}
