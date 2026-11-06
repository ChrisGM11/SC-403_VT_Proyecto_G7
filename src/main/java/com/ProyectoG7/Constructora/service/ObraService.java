package com.ProyectoG7.Constructora.service;

import com.ProyectoG7.Constructora.domain.Obra;
import com.ProyectoG7.Constructora.repository.ObraRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ObraService {

    private final ObraRepository obraRepository;

    @Transactional(readOnly = true)
    public List<Obra> listarObras() {
        return obraRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Obra buscarObra(Long id) {
        return obraRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public boolean clienteTieneObras(Long idCliente) {
        return obraRepository.existsByCliente_IdCliente(idCliente);
    }

    @Transactional
    public void guardarObra(Obra obra) {
        obraRepository.save(obra);
    }
}
