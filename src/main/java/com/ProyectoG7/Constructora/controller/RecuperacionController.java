package com.ProyectoG7.Constructora.controller;

import com.ProyectoG7.Constructora.service.RecuperacionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RecuperacionController {

    private static final int LONGITUD_MINIMA = 8;

    private final RecuperacionService recuperacionService;

    public RecuperacionController(RecuperacionService recuperacionService) {
        this.recuperacionService = recuperacionService;
    }

    @GetMapping("/recuperar")
    public String recuperar() {
        return "recuperar";
    }

    @PostMapping("/recuperar")
    public String enviarEnlace(@RequestParam("correo") String correo, RedirectAttributes ra) {
        recuperacionService.solicitarRecuperacion(correo);
        ra.addFlashAttribute("enviado", true); // siempre, exista o no el correo
        return "redirect:/recuperar";
    }

    @GetMapping("/restablecer")
    public String restablecer(@RequestParam(value = "token", required = false) String token, Model model) {
        model.addAttribute("token", token);
        model.addAttribute("tokenValido", recuperacionService.tokenValido(token));
        return "restablecer";
    }

    @PostMapping("/restablecer")
    public String guardarPassword(@RequestParam("token") String token,
            @RequestParam("password") String password,
            @RequestParam("confirmar") String confirmar,
            RedirectAttributes ra) {

        if (!recuperacionService.tokenValido(token)) {
            ra.addAttribute("token", token);
            return "redirect:/restablecer";
        }
        if (password == null || password.length() < LONGITUD_MINIMA) {
            ra.addAttribute("token", token);
            ra.addFlashAttribute("errorKey", "restablecer.error.longitud");
            return "redirect:/restablecer";
        }
        if (!password.equals(confirmar)) {
            ra.addAttribute("token", token);
            ra.addFlashAttribute("errorKey", "restablecer.error.coincidencia");
            return "redirect:/restablecer";
        }
        if (!recuperacionService.restablecerPassword(token, password)) {
            ra.addAttribute("token", token);
            return "redirect:/restablecer";
        }
        return "redirect:/login?restablecido";
    }
}