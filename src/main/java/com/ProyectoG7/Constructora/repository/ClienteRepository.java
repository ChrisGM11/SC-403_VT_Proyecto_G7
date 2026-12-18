package com.ProyectoG7.Constructora.repository;

import com.ProyectoG7.Constructora.domain.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByIdentificacion(String identificacion);

    boolean existsByIdentificacionAndIdClienteNot(
            String identificacion, Long idCliente);

    List<Cliente> findByNombreContainingIgnoreCaseOrIdentificacionContainingIgnoreCase(
            String nombre, String identificacion);

    Cliente findByUsuario_IdUsuario(Integer idUsuario);

}
