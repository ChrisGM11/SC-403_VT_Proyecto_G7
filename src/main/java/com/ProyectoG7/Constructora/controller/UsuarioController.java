package com.ProyectoG7.Constructora.controller;

import com.ProyectoG7.Constructora.domain.Usuario;
import com.ProyectoG7.Constructora.service.RolService;
import com.ProyectoG7.Constructora.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/usuario")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final RolService rolService;https://github.com/ChrisGM11/SC-403_VT_Proyecto_G7/pull/2/conflict?name=src%252Fmain%252Fjava%252Fcom%252FProyectoG7%252FConstructora%252Fcontroller%252FUsuarioController.java&base_oid=8f40430bae966659ab0ed22f3e2f65e6e79ca91f&head_oid=4e5c6e657ca66f1ef9275ffe0ec7b69ef4a9f2f6
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(Model model) {
        var usuarios = usuarioService.getUsuarios();
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("totalUsuarios", usuarios.size());
        return "usuario/listado";
    }

    @GetMapping("/nuevo")
    public String usuarioNuevo(Usuario usuario, Model model) {
        var roles = rolService.getRoles();
        model.addAttribute("roles", roles);
        return "usuario/modifica";
    }

    @GetMapping("/modifica/{idUsuario}")
    public String usuarioModificar(Usuario usuario, Model model) {
        usuario = usuarioService.getUsuario(usuario);
        var roles = rolService.getRoles();
        model.addAttribute("usuario", usuario);
        model.addAttribute("roles", roles);
        return "usuario/modifica";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Usuario usuario,
            BindingResult bindingResult,
            @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile,
            RedirectAttributes redirectAttributes) {
        String titulo = "todoOK";
        String mensaje = "mensaje.actualizado";
        if (bindingResult.hasErrors()) {
            titulo = "error";
            mensaje = "usuario.error404";
        } else {
            try {
                usuarioService.save(usuario, imagenFile);
            } catch (DataIntegrityViolationException e) {
                titulo = "error";
                mensaje = "usuario.error05";
            }
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/usuario/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idUsuario,
            RedirectAttributes redirectAttributes) {
        String titulo = "todoOK";
        String mensaje = "mensaje.eliminado";
        try {
            usuarioService.delete(idUsuario);
        } catch (IllegalArgumentException e) {
            titulo = "error";
            mensaje = "usuario.error01";
        } catch (IllegalStateException e) {
            titulo = "error";
            mensaje = "usuario.error02";
        } catch (Exception e) {
            titulo = "error";
            mensaje = "usuario.error03";
        }
        redirectAttributes.addFlashAttribute(titulo, messageSource.getMessage(mensaje, null, Locale.getDefault()));
        return "redirect:/usuario/listado";
    }
}
