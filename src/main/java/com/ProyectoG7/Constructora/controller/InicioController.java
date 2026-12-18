package com.ProyectoG7.Constructora.controller;

import com.ProyectoG7.Constructora.domain.Usuario;
import com.ProyectoG7.Constructora.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class InicioController {

    private final UsuarioService usuarioService;

    // Muestra la pantalla de inicio de sesion
    @GetMapping("/")
    public String index() {
        return "index";
    }

    // Historia de usuario 1
    @PostMapping("/login")
    public String procesarLogin(@RequestParam("correo") String correo,
            @RequestParam("contrasena") String contrasena,
            HttpSession session,
            Model model) {
        // Limpiamos posibles espacios en blanco al inicio o final
        String correoLimpio = correo != null ? correo.trim() : "";
        String contrasenaLimpia = contrasena != null ? contrasena.trim() : "";

        Usuario usuario = usuarioService.getUsuarioPorCorreo(correoLimpio);

        if (usuario != null && usuario.isActivo() && usuario.getContrasena().equals(contrasena)) {
            // Guardamos al usuario para cumplir con la historia de usuario 3
            session.setAttribute("usuarioLogueado", usuario);
            return "redirect:/principal";
        } else {
            model.addAttribute("error", "Correo o contraseña incorrectos, o cuenta inactiva.");
            return "index";
        }
    }

    // Vista de la pagina principal como en la historia de usuario 2
    @GetMapping("/principal")
    public String dashboard(HttpSession session, Model model) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");
        if (usuario == null) {
            return "redirect:/";
        }
        model.addAttribute("usuario", usuario);
        return "principal";
    }

    // Cerrar sesión
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
