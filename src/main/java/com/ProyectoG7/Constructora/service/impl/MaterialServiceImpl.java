package com.ProyectoG7.Constructora.service.impl;

import com.ProyectoG7.Constructora.domain.Material;
import com.ProyectoG7.Constructora.repository.MaterialRepository;
import com.ProyectoG7.Constructora.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class MaterialServiceImpl implements MaterialService {

    @Autowired
    private MaterialRepository materialRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Material> getMateriales() {
        return materialRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Material getMaterial(Material material) {
        return materialRepository.findById(material.getIdMaterial()).orElse(null);
    }

    @Override
    @Transactional
    public void save(Material material) {
        materialRepository.save(material);
    }

    @Override
    @Transactional
    public void delete(Material material) {
        materialRepository.delete(material);
    }

    // HU-15: Retorna materiales bajo stock mínimo
    @Override
    @Transactional(readOnly = true)
    public List<Material> getMaterialesBajoMinimo() {
        return materialRepository.findMaterialesBajoMinimo();
    }
}
