package com.ProyectoG7.Constructora.controller;

import com.ProyectoG7.Constructora.domain.Cliente;
import com.ProyectoG7.Constructora.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping({"", "/listado"})
    public String listar(
            @RequestParam(required = false) String buscar,
            Model model) {

        model.addAttribute("clientes",
                clienteService.buscarClientes(buscar));

        model.addAttribute("buscar", buscar);

        return "clientes/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("cliente", new Cliente());
        return "clientes/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Cliente cliente, Model model) {

        boolean duplicada;

        if (cliente.getIdCliente() == null) {
            duplicada = clienteService.identificacionExiste(
                    cliente.getIdentificacion());
        } else {
            duplicada = clienteService.identificacionExisteEnOtroCliente(
                    cliente.getIdentificacion(),
                    cliente.getIdCliente());
        }

        if (duplicada) {
            model.addAttribute("cliente", cliente);
            model.addAttribute("error",
                    "Ya existe un cliente con esa identificación.");

            return "clientes/formulario";
        }

        if (cliente.getIdCliente() == null) {
            cliente.setActivo(true);
        } else {
            Cliente existente = clienteService.buscarCliente(
                    cliente.getIdCliente());

            if (existente == null) {
                return "redirect:/clientes";
            }

            cliente.setActivo(existente.getActivo());
            cliente.setUsuario(existente.getUsuario());
        }

        clienteService.guardarCliente(cliente);

        return "redirect:/clientes";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        Cliente cliente = clienteService.buscarCliente(id);

        if (cliente == null) {
            return "redirect:/clientes";
        }

        model.addAttribute("cliente", cliente);
        return "clientes/formulario";
    }

    @PostMapping("/desactivar/{id}")
    public String desactivar(@PathVariable Long id) {

        Cliente cliente = clienteService.buscarCliente(id);

        if (cliente != null) {
            clienteService.desactivarCliente(id);
        }

        return "redirect:/clientes";
    }

}
