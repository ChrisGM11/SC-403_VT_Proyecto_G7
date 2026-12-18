package com.ProyectoG7.Constructora.controller;

import com.ProyectoG7.Constructora.domain.Material;
import com.ProyectoG7.Constructora.service.MaterialService;
// Importa tu FirebaseStorageService del paquete correspondiente
// import com.proyecto.service.FirebaseStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/material")
public class MaterialController {

    @Autowired
    private MaterialService materialService;

    // Asumiendo que el servicio de Firebase ya está implementado en tu grupo
    // @Autowired
    // private FirebaseStorageService firebaseStorageService;

    // HU-11: Listado general de materiales
    @GetMapping("/listado")
    public String listado(Model model) {
        List<Material> materiales = materialService.getMateriales();
        model.addAttribute("materiales", materiales);
        model.addAttribute("totalMateriales", materiales.size());
        
        // HU-15: Mostrar cantidad de alertas en la vista
        List<Material> alertas = materialService.getMaterialesBajoMinimo();
        model.addAttribute("totalAlertas", alertas.size());
        
        return "material/listado";
    }
    
    // HU-15: Vista exclusiva para materiales bajo stock
    @GetMapping("/alertas")
    public String alertas(Model model) {
        List<Material> materialesBajoMinimo = materialService.getMaterialesBajoMinimo();
        model.addAttribute("materiales", materialesBajoMinimo);
        return "material/alertas";
    }

    @GetMapping("/nuevo")
    public String nuevo(Material material) {
        return "material/modifica";
    }

    // HU-11: Guardar material con imagen en Firebase
    @PostMapping("/guardar")
    public String guardar(Material material, @RequestParam("imagenFile") MultipartFile imagenFile) {
        // Validación extra de stock negativo (también está en @PrePersist)
        if (material.getCantidadDisponible() < 0) {
            material.setCantidadDisponible(0);
        }
        
        // Descomentar cuando el servicio Firebase esté en el proyecto grupal:
        /*
        if (!imagenFile.isEmpty()) {
            materialService.save(material);
            try {
                String rutaImagen = firebaseStorageService.uploadImage(imagenFile, "materiales", material.getIdMaterial());
                material.setRutaImagen(rutaImagen);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        */
        materialService.save(material);
        return "redirect:/material/listado";
    }

    @GetMapping("/eliminar/{idMaterial}")
    public String eliminar(Material material) {
        materialService.delete(material);
        return "redirect:/material/listado";
    }

    @GetMapping("/modificar/{idMaterial}")
    public String modificar(Material material, Model model) {
        material = materialService.getMaterial(material);
        model.addAttribute("material", material);
        return "material/modifica";
    }
}
