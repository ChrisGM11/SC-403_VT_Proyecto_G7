package com.ProyectoG7.Constructora.controller;

import com.ProyectoG7.Constructora.domain.ObraPersonal;
import com.ProyectoG7.Constructora.domain.Usuario;
import com.ProyectoG7.Constructora.service.ObraPersonalService;
import com.ProyectoG7.Constructora.service.ObraService;
import com.ProyectoG7.Constructora.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/obras/personal")
public class ObraPersonalController {

    private final ObraPersonalService obraPersonalService;
    private final ObraService obraService;
    private final UsuarioService usuarioService;

    private boolean esAdministrador(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

        return usuario != null
                && usuario.getRol() != null
                && "ADMIN".equals(usuario.getRol().getNombre());
    }

    @GetMapping("/{id}")
    public String listado(@PathVariable Long id, 
            Model model, HttpSession session) {

        if (!esAdministrador(session)) {
            return "redirect:/";
        }

        var obra = obraService.buscarObra(id);

        if (obra == null) {
            return "redirect:/obras";
        }

        model.addAttribute("obra", obra);
        model.addAttribute("personal", 
                obraPersonalService.listarPorObra(id));
        model.addAttribute("usuarios", usuarioService.getUsuarios());

        return "obras/personal";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam Long idObra,
            @RequestParam Integer idUsuario,
            HttpSession session) {

        if (!esAdministrador(session)) {
            return "redirect:/";
        }

        var obra = obraService.buscarObra(idObra);

        Usuario usuario = new Usuario();
        usuario.setIdUsuario(idUsuario);
        usuario = usuarioService.getUsuario(usuario);

        if (obra == null || usuario == null
                || !usuario.isActivo()
                || usuario.getRol() == null) {
            return "redirect:/obras/personal/" + idObra;
        }

        String rol = usuario.getRol().getNombre();

        if (!rol.equals("INGENIERO") && !rol.equals("BODEGUERO")) {
            return "redirect:/obras/personal/" + idObra;
        }

        for (ObraPersonal personal : obraPersonalService.listarPorObra(idObra)) {
            if (personal.getUsuario().getIdUsuario().equals(idUsuario)) {
                return "redirect:/obras/personal/" + idObra;
            }
        }

        ObraPersonal asignacion = new ObraPersonal();
        asignacion.setObra(obra);
        asignacion.setUsuario(usuario);

        obraPersonalService.guardar(asignacion);

        return "redirect:/obras/personal/" + idObra;
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Long idAsignacion,
            @RequestParam Long idObra,
            HttpSession session) {

        if (!esAdministrador(session)) {
            return "redirect:/";
        }

        for (ObraPersonal personal : obraPersonalService.listarPorObra(idObra)) {
            if (personal.getIdAsignacion().equals(idAsignacion)) {
                obraPersonalService.eliminar(idAsignacion);
                break;
            }
        }

        return "redirect:/obras/personal/" + idObra;
    }
}