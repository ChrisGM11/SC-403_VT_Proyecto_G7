package com.ProyectoG7.Constructora.service;

import com.ProyectoG7.Constructora.domain.Material;
import com.ProyectoG7.Constructora.domain.SolicitarMaterial;
import com.ProyectoG7.Constructora.repository.MaterialRepository;
import com.ProyectoG7.Constructora.repository.SolicitarMaterialRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author chrit
 */
@Service
public class SolicitarMaterialService {

    @Autowired
    private SolicitarMaterialRepository solicitudRepo;

    @Autowired
    private MaterialRepository materialRepo;

    // lista de todas las solicitudes
    @Transactional(readOnly = true)
    public List<SolicitarMaterial> getSolicitudes() {
        return solicitudRepo.findAll();
    }

    // listss por estado
    @Transactional(readOnly = true)
    public List<SolicitarMaterial> getSolicitudesPorEstado(String estado) {
        return solicitudRepo.findByEstado(estado);
    }

    // cumplir hisroria de usuario 12 que ingeniero cree una solicitud
    @Transactional
    public void crearSolicitud(SolicitarMaterial solicitud) {
        Material mat = materialRepo.findById(solicitud.getMaterial().getIdMaterial()).orElse(null);
        if (mat != null) {
            solicitud.setCostoUnitario(mat.getPrecioReferencia()); // guarda el precio actual
            solicitud.setFechaSolicitud(LocalDate.now());
            solicitud.setEstado("PENDIENTE");
            solicitudRepo.save(solicitud);
        }
    }

    // cumplir la historia 13 que el  bodeguero despache la solicitud (resta del stock)
    @Transactional
    public boolean despacharSolicitud(Long idSolicitud) {
        SolicitarMaterial sol = solicitudRepo.findById(idSolicitud).orElse(null);
        if (sol != null && "PENDIENTE".equals(sol.getEstado())) {
            Material mat = sol.getMaterial();
            // se valdia que haya suficiente en bodega
            if (mat.getCantidadDisponible() >= sol.getCantidad()) {
                mat.setCantidadDisponible(mat.getCantidadDisponible() - sol.getCantidad());
                materialRepo.save(mat);

                sol.setEstado("DESPACHADA");
                solicitudRepo.save(sol);
                return true;
            }
        }
        return false; // no hay stock sufciiente o no estaba pendiente
    }

    // cumplir con la historia de ususrio 13 que el bodeguero rechazs la solicitud (no se retsa del stock)
    @Transactional
    public void rechazarSolicitud(Long idSolicitud) {
        SolicitarMaterial sol = solicitudRepo.findById(idSolicitud).orElse(null);
        if (sol != null && "PENDIENTE".equals(sol.getEstado())) {
            sol.setEstado("RECHAZADA");
            solicitudRepo.save(sol);
        }
    }

    // cumplir con la historia 20 reporte de los materisles despachados a una obra en un rango de fechas
    @Transactional(readOnly = true)
    public List<SolicitarMaterial> generarReporteObra(Long idObra, LocalDate inicio, LocalDate fin) {
        if (idObra != null && idObra > 0) {
            return solicitudRepo.findByObraIdObraAndEstadoAndFechaSolicitudBetween(
                    idObra, "DESPACHADA", inicio, fin);
        }
        return solicitudRepo.findByEstadoAndFechaSolicitudBetween("DESPACHADA", inicio, fin);
    }
}
