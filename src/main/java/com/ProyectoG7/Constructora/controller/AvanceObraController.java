package com.ProyectoG7.Constructora.controller;

import com.ProyectoG7.Constructora.domain.Usuario;
import com.ProyectoG7.Constructora.service.AvanceObraService;
import com.ProyectoG7.Constructora.service.ObraPersonalService;
import com.ProyectoG7.Constructora.service.ObraService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.ProyectoG7.Constructora.domain.AvanceObra;
import java.time.LocalDateTime;
import com.ProyectoG7.Constructora.service.FirebaseStorageService;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

@Controller
@RequiredArgsConstructor
@RequestMapping("/obras/avances")
public class AvanceObraController {

    private final AvanceObraService avanceObraService;
    private final ObraPersonalService obraPersonalService;
    private final ObraService obraService;
    private final FirebaseStorageService firebaseStorageService;

    private boolean puedeRegistrar(Long idObra, HttpSession session) {

        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

        if (usuario == null || usuario.getRol() == null
                || !"INGENIERO".equals(usuario.getRol().getNombre())) {
            return false;
        }

        return obraPersonalService.listarPorUsuario(usuario.getIdUsuario())
                .stream()
                .anyMatch(p -> p.getObra().getIdObra().equals(idObra));
    }

    @GetMapping("/{id}")
    public String listado(@PathVariable Long id,
            Model model, HttpSession session) {

        if (!puedeRegistrar(id, session)) {
            return "redirect:/obras";
        }

        var obra = obraService.buscarObra(id);

        if (obra == null) {
            return "redirect:/obras";
        }

        model.addAttribute("obra", obra);
        model.addAttribute("avances", avanceObraService.listarPorObra(id));

        return "obras/avances";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam Long idObra,
            @RequestParam String descripcion,
            @RequestParam Integer porcentaje,
            @RequestParam("imagen") MultipartFile imagen,
            HttpSession session, Model model) {

        if (!puedeRegistrar(idObra, session)) {
            return "redirect:/obras";
        }

        var obra = obraService.buscarObra(idObra);

        if (obra == null) {
            return "redirect:/obras";
        }

        var avances = avanceObraService.listarPorObra(idObra);

        if (descripcion.isBlank() || descripcion.length() > 500
                || porcentaje < 0 || porcentaje > 100) {

            model.addAttribute("error", "Datos incorrectos.");
            model.addAttribute("obra", obra);
            model.addAttribute("avances", avances);

            return "obras/avances";
        }

        if (!avances.isEmpty()
                && porcentaje < avances.get(0).getPorcentaje()) {

            model.addAttribute("error",
                    "El porcentaje no puede ser menor al avance anterior.");
            model.addAttribute("obra", obra);
            model.addAttribute("avances", avances);

            return "obras/avances";
        }

        if (!imagen.isEmpty()) {

            String tipo = imagen.getContentType();

            if (tipo == null
                    || !(tipo.equals("image/jpeg")
                    || tipo.equals("image/png")
                    || tipo.equals("image/webp"))) {

                model.addAttribute("error",
                        "Solo se permiten imágenes JPG, PNG y WEBP.");
                model.addAttribute("obra", obra);
                model.addAttribute("avances", avances);

                return "obras/avances";
            }
        }
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

        AvanceObra avance = new AvanceObra();

        avance.setObra(obra);
        avance.setUsuario(usuario);
        avance.setDescripcion(descripcion);
        avance.setPorcentaje(porcentaje);
        avance.setFechaRegistro(LocalDateTime.now());

        avanceObraService.guardar(avance);
        if (!imagen.isEmpty()) {
            try {
                String ruta = firebaseStorageService.uploadImage(
                        imagen, "avances",
                        Math.toIntExact(avance.getIdAvance()));

                avance.setRutaImagen(ruta);
                avanceObraService.guardar(avance);

            } catch (IOException e) {
                model.addAttribute("error",
                        "El avance se guardó, pero no se pudo subir la imagen.");
                model.addAttribute("obra", obra);
                model.addAttribute("avances",
                        avanceObraService.listarPorObra(idObra));

                return "obras/avances";
            }
        }

        return "redirect:/obras/avances/" + idObra;
    }
}
