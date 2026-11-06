package com.ProyectoG7.Constructora.service;

import com.ProyectoG7.Constructora.domain.Cliente;
import com.ProyectoG7.Constructora.repository.ClienteRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    @Transactional(readOnly = true)
    public List<Cliente> listarClientes() {
        return clienteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Cliente> buscarClientes(String texto) {

        if (texto == null || texto.isBlank()) {
            return clienteRepository.findAll();
        }

        return clienteRepository
                .findByNombreContainingIgnoreCaseOrIdentificacionContainingIgnoreCase(
                        texto, texto);
    }

    @Transactional(readOnly = true)
    public Cliente buscarCliente(Long id) {
        return clienteRepository.findById(id).orElse(null);
    }

    @Transactional(readOnly = true)
    public boolean identificacionExiste(String identificacion) {
        return clienteRepository.existsByIdentificacion(identificacion);
    }

    @Transactional(readOnly = true)
    public boolean identificacionExisteEnOtroCliente(
            String identificacion, Long idCliente) {

        return clienteRepository
                .existsByIdentificacionAndIdClienteNot(
                        identificacion, idCliente);
    }

    @Transactional
    public void guardarCliente(Cliente cliente) {
        clienteRepository.save(cliente);
    }

    @Transactional
    public void eliminarCliente(Long id) {
        clienteRepository.deleteById(id);
    }

    @Transactional
    public void desactivarCliente(Long id) {

        Cliente cliente = clienteRepository.findById(id).orElse(null);

        if (cliente != null) {
            cliente.setActivo(false);
            clienteRepository.save(cliente);
        }
    }

}
