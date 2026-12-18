package com.ProyectoG7.Constructora.controller;

import com.ProyectoG7.Constructora.domain.SolicitarMaterial;
import com.ProyectoG7.Constructora.service.MaterialService;
import com.ProyectoG7.Constructora.service.ObraService;
import com.ProyectoG7.Constructora.service.SolicitarMaterialService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 *
 * @author chrit
 */
@Controller
@RequestMapping("/solicitudes")
public class SolicitarMaterialController {

    @Autowired
    private SolicitarMaterialService solicitudService;

    @Autowired
    private MaterialService materialService;

    @Autowired
    private ObraService obraService;

    // pantalla principal de solicitudes para el ingeniero y el bodeguero
    @GetMapping("/listado")
    public String listado(Model model) {
        model.addAttribute("solicitudes", solicitudService.getSolicitudes());
        //formulario para solicitar material
        model.addAttribute("solicitud", new SolicitarMaterial());
        model.addAttribute("materiales", materialService.getMateriales());
        model.addAttribute("obras", obraService.listarObras());
        return "solicitudes/listado";
    }

    // guardar las solicitudes del ingeniero
    @PostMapping("/guardar")
    public String guardar(SolicitarMaterial solicitud, RedirectAttributes redirect) {
        solicitudService.crearSolicitud(solicitud);
        redirect.addFlashAttribute("todoOK", "Solicitud creada correctamente.");
        return "redirect:/solicitudes/listado";
    }

    // el bodeguero despacha la solicitud
    @GetMapping("/despachar/{id}")
    public String despachar(@PathVariable("id") Long id, RedirectAttributes redirect) {
        boolean exito = solicitudService.despacharSolicitud(id);
        if (exito) {
            redirect.addFlashAttribute("todoOK", "Material despachado y descontado de bodega.");
        } else {
            redirect.addFlashAttribute("error", "No hay stock suficiente para despachar esta solicitud.");
        }
        return "redirect:/solicitudes/listado";
    }

    // bodeguero rechaza la solicitud
    @GetMapping("/rechazar/{id}")
    public String rechazar(@PathVariable("id") Long id, RedirectAttributes redirect) {
        solicitudService.rechazarSolicitud(id);
        redirect.addFlashAttribute("todoOK", "Solicitud rechazada.");
        return "redirect:/solicitudes/listado";
    }

    // reprte de los materiales por obra y fechas
    @GetMapping("/reporte")
    public String reporte(
            @RequestParam(value = "idObra", required = false) Long idObra,
            @RequestParam(value = "fechaInicio", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam(value = "fechaFin", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
            Model model) {

        model.addAttribute("obras", obraService.listarObras());

        if (fechaInicio != null && fechaFin != null) {
            List<SolicitarMaterial> resultados = solicitudService.generarReporteObra(idObra, fechaInicio, fechaFin);
            double totalGastado = resultados.stream().mapToDouble(SolicitarMaterial::getCostoTotal).sum();

            model.addAttribute("resultados", resultados);
            model.addAttribute("totalGastado", totalGastado);
            model.addAttribute("idObraSeleccionada", idObra);
            model.addAttribute("fechaInicio", fechaInicio);
            model.addAttribute("fechaFin", fechaFin);
        }

        return "solicitudes/reporte";
    }
}
