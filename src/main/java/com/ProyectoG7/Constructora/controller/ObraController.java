package com.ProyectoG7.Constructora.controller;

import com.ProyectoG7.Constructora.domain.Cliente;
import com.ProyectoG7.Constructora.domain.Obra;
import com.ProyectoG7.Constructora.service.ClienteService;
import com.ProyectoG7.Constructora.service.ObraService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.ProyectoG7.Constructora.domain.Usuario;
import com.ProyectoG7.Constructora.service.ObraPersonalService;
import jakarta.servlet.http.HttpSession;

@Controller
@RequiredArgsConstructor
@RequestMapping("/obras")
public class ObraController {

    private final ObraService obraService;
    private final ClienteService clienteService;
    private final ObraPersonalService obraPersonalService;

    @GetMapping({"", "/listado"})
    public String listar(Model model, HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuario == null || usuario.getRol() == null) {
            return "redirect:/";
        }
        if ("ADMIN".equals(usuario.getRol().getNombre())) {
            model.addAttribute("obras", obraService.listarObras());
        } else if ("INGENIERO".equals(usuario.getRol().getNombre())) {
            var obras = obraPersonalService
                    .listarPorUsuario(usuario.getIdUsuario())
                    .stream()
                    .map(personal -> personal.getObra())
                    .toList();
            model.addAttribute("obras", obras);
        } else {
            return "redirect:/principal";
        }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("obras", obraService.listarObras());
        return "obras/listado";
    }

    @GetMapping("/nueva")
    public String nueva(Model model, HttpSession session) {

        if (!esAdministrador(session)) {
            return "redirect:/obras";
        }

        model.addAttribute("obra", new Obra());
        model.addAttribute("clientes", clienteService.listarClientes());
        return "obras/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Obra obra, HttpSession session) {

        if (!esAdministrador(session)) {
            return "redirect:/obras";
        }

        if (obra.getCliente() == null
                || obra.getCliente().getIdCliente() == null) {
            return "redirect:/obras/nueva";
        }

        Cliente cliente = clienteService.buscarCliente(
                obra.getCliente().getIdCliente());

        if (cliente == null) {
            return "redirect:/obras/nueva";
        }

        obra.setCliente(cliente);

        if (obra.getFechaInicio() == null
                || obra.getFechaFinEstimada() == null
                || obra.getFechaFinEstimada().isBefore(obra.getFechaInicio())) {
            return "redirect:/obras/nueva";
        }

        if (obra.getPresupuesto() == null
                || obra.getPresupuesto().signum() < 0
                || obra.getIngeniero() == null
                || obra.getIngeniero().isBlank()) {
            return "redirect:/obras/nueva";
        }

        // Toda obra nueva inicia en Planificación
        obra.setEstado("Planificación");
        obraService.guardarObra(obra);

        return "redirect:/obras";
    }

    @GetMapping("/estado/{id}")
    public String editarEstado(@PathVariable Long id, Model model,
            HttpSession session) {

        if (!puedeAcceder(id, session)) {
            return "redirect:/obras";
        }

        Obra obra = obraService.buscarObra(id);

        if (obra == null) {
            return "redirect:/obras";
        }

        model.addAttribute("obra", obra);

        return "obras/estado";
    }

    @PostMapping("/estado/guardar")
    public String guardarEstado(@RequestParam Long idObra,
            @RequestParam String estado, HttpSession session) {

        if (!puedeAcceder(idObra, session)) {
            return "redirect:/obras";
        }

        Obra obra = obraService.buscarObra(idObra);

        if (obra == null) {
            return "redirect:/obras";
        }

        if (!estado.equals("Planificación")
                && !estado.equals("En ejecución")
                && !estado.equals("Pausada")
                && !estado.equals("Finalizada")) {
            return "redirect:/obras";
        }

        obra.setEstado(estado);
        obraService.guardarObra(obra);

        return "redirect:/obras";
    }

    private boolean puedeAcceder(Long idObra, HttpSession session) {

        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

        if (usuario == null || usuario.getRol() == null) {
            return false;
        }

        if ("ADMIN".equals(usuario.getRol().getNombre())) {
            return true;
        }

        if ("INGENIERO".equals(usuario.getRol().getNombre())) {
            return obraPersonalService.listarPorUsuario(usuario.getIdUsuario())
                    .stream()
                    .anyMatch(p -> p.getObra().getIdObra().equals(idObra));
        }

        return false;
    }

    private boolean esAdministrador(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

        return usuario != null
                && usuario.getRol() != null
                && "ADMIN".equals(usuario.getRol().getNombre());
    }
}
