package com.ProyectoG7.Constructora.repository;

import com.ProyectoG7.Constructora.domain.Cotizacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CotizacionRepository
        extends JpaRepository<Cotizacion, Long> {

    List<Cotizacion> findAllByOrderByFechaCreacionDesc();

    List<Cotizacion> findByCliente_IdClienteOrderByFechaCreacionDesc(
            Long idCliente);
}
