package com.ProyectoG7.Constructora.service;

import com.ProyectoG7.Constructora.domain.ObraPersonal;
import com.ProyectoG7.Constructora.repository.ObraPersonalRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ObraPersonalService {

    @Autowired
    private ObraPersonalRepository obraPersonalRepository;

    public List<ObraPersonal> listarPorObra(Long idObra) {
        return obraPersonalRepository.findByObra_IdObra(idObra);
    }

    public void guardar(ObraPersonal obraPersonal) {
        obraPersonalRepository.save(obraPersonal);
    }

    public void eliminar(Long idAsignacion) {
        obraPersonalRepository.deleteById(idAsignacion);
    }

    public List<ObraPersonal> listarPorUsuario(Integer idUsuario) {
        return obraPersonalRepository.findByUsuario_IdUsuario(idUsuario);
    }
}
