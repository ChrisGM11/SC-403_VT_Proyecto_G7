package com.ProyectoG7.Constructora.service;

import com.ProyectoG7.Constructora.domain.Material;
import java.util.List;

public interface MaterialService {
    // HU-11
    List<Material> getMateriales();
    Material getMaterial(Material material);
    void save(Material material);
    void delete(Material material);
    
    // HU-15
    List<Material> getMaterialesBajoMinimo();
}
