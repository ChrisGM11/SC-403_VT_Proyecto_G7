package com.ProyectoG7.Constructora.service;

import com.ProyectoG7.Constructora.domain.AvanceObra;
import com.ProyectoG7.Constructora.repository.AvanceObraRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AvanceObraService {

    @Autowired
    private AvanceObraRepository avanceObraRepository;

    public List<AvanceObra> listarPorObra(Long idObra) {
        return avanceObraRepository
                .findByObra_IdObraOrderByFechaRegistroDesc(idObra);
    }

    public void guardar(AvanceObra avance) {
        avanceObraRepository.save(avance);
    }
}