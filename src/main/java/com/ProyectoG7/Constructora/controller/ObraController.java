package com.ProyectoG7.Constructora.controller;

import com.ProyectoG7.Constructora.domain.Cliente;
import com.ProyectoG7.Constructora.domain.Obra;
import com.ProyectoG7.Constructora.service.ClienteService;
import com.ProyectoG7.Constructora.service.ObraService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/obras")
public class ObraController {

    private final ObraService obraService;
    private final ClienteService clienteService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("obras", obraService.listarObras());
        return "obras/listado";
    }

    @GetMapping("/nueva")
    public String nueva(Model model) {
        model.addAttribute("obra", new Obra());
        model.addAttribute("clientes", clienteService.listarClientes());
        return "obras/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(@ModelAttribute Obra obra) {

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
    public String editarEstado(@PathVariable Long id, Model model) {

        Obra obra = obraService.buscarObra(id);

        if (obra == null) {
            return "redirect:/obras";
        }

        model.addAttribute("obra", obra);

        return "obras/estado";
    }

    @PostMapping("/estado/guardar")
    public String guardarEstado(@RequestParam Long idObra,
            @RequestParam String estado) {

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

}
