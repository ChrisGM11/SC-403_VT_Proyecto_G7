package com.ProyectoG7.Constructora.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MisObrasController {

    @GetMapping("/mis-obras")
    public String misObras() {
        return "mis-obras";
    }
}