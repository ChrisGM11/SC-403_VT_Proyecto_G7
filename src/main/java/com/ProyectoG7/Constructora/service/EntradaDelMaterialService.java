package com.ProyectoG7.Constructora.service;

import com.ProyectoG7.Constructora.domain.EntradaDelMaterial;
import com.ProyectoG7.Constructora.domain.Material;
import com.ProyectoG7.Constructora.repository.EntradaDelMaterialRepository;
import com.ProyectoG7.Constructora.repository.MaterialRepository;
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
public class EntradaDelMaterialService {

    @Autowired
    private EntradaDelMaterialRepository entradaRepo;

    @Autowired
    private MaterialRepository materialRepo;

    @Transactional(readOnly = true)
    public List<EntradaDelMaterial> getEntradas() {
        return entradaRepo.findAll();
    }

    // cumplir la historia 14 de registrar la compra al proveedor y sumar al stock de bodega
    @Transactional
    public void registrarEntrada(EntradaDelMaterial entrada) {
        Material mat = materialRepo.findById(entrada.getMaterial().getIdMaterial()).orElse(null);
        if (mat != null && entrada.getCantidad() > 0) {
            // aumentar las existencias de la bodega
            mat.setCantidadDisponible(mat.getCantidadDisponible() + entrada.getCantidad());
            materialRepo.save(mat);

            // guardar el registro de la compra y cuanto se invirtio
            if (entrada.getFechaEntrada() == null) {
                entrada.setFechaEntrada(LocalDate.now());
            }
            entradaRepo.save(entrada);
        }
    }
}
