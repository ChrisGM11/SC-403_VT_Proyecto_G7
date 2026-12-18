package com.ProyectoG7.Constructora.controller;

import com.ProyectoG7.Constructora.domain.Cliente;
import com.ProyectoG7.Constructora.domain.Usuario;
import com.ProyectoG7.Constructora.service.ClienteService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    private boolean esAdministrador(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

        return usuario != null
                && usuario.getRol() != null
                && "ADMIN".equals(usuario.getRol().getNombre());
    }

    @GetMapping({"", "/listado"})
    public String listar(
            @RequestParam(required = false) String buscar,
            Model model,
            HttpSession session) {

        if (!esAdministrador(session)) {
            return "redirect:/principal";
        }

        model.addAttribute("clientes",
                clienteService.buscarClientes(buscar));
        model.addAttribute("buscar", buscar);

        return "clientes/listado";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model, HttpSession session) {
        if (!esAdministrador(session)) {
            return "redirect:/principal";
        }

        model.addAttribute("cliente", new Cliente());
        return "clientes/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Cliente cliente,
            Model model,
            HttpSession session) {

        if (!esAdministrador(session)) {
            return "redirect:/principal";
        }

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
        }

        clienteService.guardarCliente(cliente);

        return "redirect:/clientes";
    }

    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            Model model,
            HttpSession session) {

        if (!esAdministrador(session)) {
            return "redirect:/principal";
        }

        Cliente cliente = clienteService.buscarCliente(id);

        if (cliente == null) {
            return "redirect:/clientes";
        }

        model.addAttribute("cliente", cliente);
        return "clientes/formulario";
    }

    @PostMapping("/desactivar/{id}")
    public String desactivar(
            @PathVariable Long id,
            HttpSession session) {

        if (!esAdministrador(session)) {
            return "redirect:/principal";
        }
    public String desactivar(@PathVariable Long id) {

        Cliente cliente = clienteService.buscarCliente(id);

        if (cliente != null) {
            clienteService.desactivarCliente(id);
        }

        return "redirect:/clientes";
    }

}
