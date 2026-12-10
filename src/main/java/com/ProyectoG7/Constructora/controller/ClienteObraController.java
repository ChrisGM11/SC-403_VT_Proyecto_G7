package com.ProyectoG7.Constructora.controller;

import com.ProyectoG7.Constructora.domain.Usuario;
import com.ProyectoG7.Constructora.repository.ClienteRepository;
import com.ProyectoG7.Constructora.service.ObraService;
import com.ProyectoG7.Constructora.service.AvanceObraService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/cliente/obras")
public class ClienteObraController {

    private final ClienteRepository clienteRepository;
    private final ObraService obraService;
    private final AvanceObraService avanceObraService;

    @GetMapping
    public String listado(Model model, HttpSession session) {

        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

        if (usuario == null || usuario.getRol() == null
                || !"CLIENTE".equals(usuario.getRol().getNombre())) {
            return "redirect:/principal";
        }

        var cliente = clienteRepository
                .findByUsuario_IdUsuario(usuario.getIdUsuario());

        if (cliente == null) {
            return "redirect:/principal";
        }

        var obras = obraService.listarObras().stream()
                .filter(o -> o.getCliente() != null
                        && o.getCliente().getIdCliente()
                                .equals(cliente.getIdCliente()))
                .toList();

        model.addAttribute("obras", obras);

        return "clientes/obras";
    }

    @GetMapping("/avances/{id}")
    public String avances(@PathVariable Long id,
            Model model, HttpSession session) {

        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

        if (usuario == null || usuario.getRol() == null
                || !"CLIENTE".equals(usuario.getRol().getNombre())) {
            return "redirect:/principal";
        }

        var cliente = clienteRepository
                .findByUsuario_IdUsuario(usuario.getIdUsuario());

        var obra = obraService.buscarObra(id);

        if (cliente == null || obra == null
                || obra.getCliente() == null
                || !obra.getCliente().getIdCliente()
                        .equals(cliente.getIdCliente())) {

            return "redirect:/cliente/obras";
        }

        model.addAttribute("obra", obra);
        model.addAttribute("avances", avanceObraService.listarPorObra(id));

        return "clientes/avances";
    }
}
