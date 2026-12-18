package com.ProyectoG7.Constructora.controller;

import com.ProyectoG7.Constructora.domain.EntradaDelMaterial;
import com.ProyectoG7.Constructora.service.EntradaDelMaterialService;
import com.ProyectoG7.Constructora.service.MaterialService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 *
 * @author chrit
 */
@Controller
@RequestMapping("/entradasMaterial")
public class EntradaDelMaterialController {

    @Autowired
    private EntradaDelMaterialService entradaService;

    @Autowired
    private MaterialService materialService;

    // mostrar el historial de compras y formulario de ingreso
    @GetMapping("/listado")
    public String listado(Model model) {
        model.addAttribute("entradas", entradaService.getEntradas());
        model.addAttribute("entrada", new EntradaDelMaterial());
        model.addAttribute("materiales", materialService.getMateriales());
        return "entradasMaterial/listado";
    }

    // registro de las comprar al proveedor y aumentar las existencias
    @PostMapping("/guardar")
    public String guardar(EntradaDelMaterial entrada, RedirectAttributes redirect) {
        entradaService.registrarEntrada(entrada);
        redirect.addFlashAttribute("todoOK", "Entrada registrada y stock actualizado en bodega.");
        return "redirect:/entradasMaterial/listado";
    }
}
