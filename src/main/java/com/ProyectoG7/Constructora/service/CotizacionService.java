package com.ProyectoG7.Constructora.service;

import com.ProyectoG7.Constructora.domain.Cotizacion;
import com.ProyectoG7.Constructora.domain.DetalleCotizacion;
import com.ProyectoG7.Constructora.repository.CotizacionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CotizacionService {

    private final CotizacionRepository cotizacionRepository;

    @Transactional(readOnly = true)
    public List<Cotizacion> listarCotizaciones() {
        return cotizacionRepository.findAllByOrderByFechaCreacionDesc();
    }

    @Transactional(readOnly = true)
    public Cotizacion buscarCotizacion(Long idCotizacion) {
        return cotizacionRepository.findById(idCotizacion).orElse(null);
    }

    @Transactional
    public Cotizacion guardarCotizacion(Cotizacion cotizacion) {

        if (cotizacion.getDetalles() == null
                || cotizacion.getDetalles().isEmpty()) {
            throw new IllegalArgumentException(
                    "La cotización debe incluir al menos una partida.");
        }

        if (cotizacion.getCliente() == null
                || cotizacion.getCliente().getIdCliente() == null) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un cliente.");
        }

        BigDecimal total = BigDecimal.ZERO;

        for (DetalleCotizacion detalle : cotizacion.getDetalles()) {
            if (detalle.getDescripcion() == null
                    || detalle.getDescripcion().isBlank()) {
                throw new IllegalArgumentException(
                        "Cada partida debe tener una descripción.");
            }

            if (detalle.getCantidad() <= 0) {
                throw new IllegalArgumentException(
                        "La cantidad debe ser mayor que cero.");
            }

            if (detalle.getPrecioUnitario() == null
                    || detalle.getPrecioUnitario().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "El precio unitario no puede ser negativo.");
            }

            detalle.setCotizacion(cotizacion);
            total = total.add(detalle.getSubTotal());
        }

        if (cotizacion.getFechaCreacion() == null) {
            cotizacion.setFechaCreacion(LocalDate.now());
        }

        if (cotizacion.getEstado() == null
                || cotizacion.getEstado().isBlank()) {
            cotizacion.setEstado("Pendiente");
        }

        cotizacion.setTotal(total);

        return cotizacionRepository.save(cotizacion);
    }
}