package com.ProyectoG7.Constructora.controller;

import com.ProyectoG7.Constructora.domain.Cliente;
import com.ProyectoG7.Constructora.domain.Cotizacion;
import com.ProyectoG7.Constructora.domain.DetalleCotizacion;
import com.ProyectoG7.Constructora.domain.Obra;
import com.ProyectoG7.Constructora.domain.Usuario;
import com.ProyectoG7.Constructora.service.ClienteService;
import com.ProyectoG7.Constructora.service.CotizacionService;
import com.ProyectoG7.Constructora.service.ObraService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.ProyectoG7.Constructora.service.CorreoService;
import jakarta.mail.MessagingException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.HtmlUtils;

@Controller
@RequiredArgsConstructor
@RequestMapping("/cotizaciones")
public class CotizacionController {

    private final CotizacionService cotizacionService;
    private final ClienteService clienteService;
    private final ObraService obraService;
    private final CorreoService correoService;

    private boolean esAdministrador(HttpSession session) {
        Usuario usuario = (Usuario) session.getAttribute("usuarioLogueado");

        return usuario != null
                && usuario.getRol() != null
                && "ADMIN".equals(usuario.getRol().getNombre());
    }

    private void cargarDatosFormulario(Model model) {
        model.addAttribute("clientes",
                clienteService.listarClientes()
                        .stream()
                        .filter(cliente -> Boolean.TRUE.equals(cliente.getActivo()))
                        .toList());

        model.addAttribute("obras", obraService.listarObras());
    }

    @GetMapping
    public String listar(Model model, HttpSession session) {
        if (!esAdministrador(session)) {
            return "redirect:/principal";
        }

        model.addAttribute("cotizaciones",
                cotizacionService.listarCotizaciones());

        return "cotizacion/listado";
    }

    @GetMapping("/nueva")
    public String nueva(Model model, HttpSession session) {
        if (!esAdministrador(session)) {
            return "redirect:/principal";
        }

        Cotizacion cotizacion = new Cotizacion();
        cotizacion.getDetalles().add(new DetalleCotizacion());

        model.addAttribute("cotizacion", cotizacion);
        cargarDatosFormulario(model);

        return "cotizacion/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Cotizacion cotizacion,
            Model model,
            HttpSession session) {

        if (!esAdministrador(session)) {
            return "redirect:/principal";
        }

        Long idCliente = cotizacion.getCliente() == null
                ? null
                : cotizacion.getCliente().getIdCliente();

        if (idCliente == null) {
            model.addAttribute("error", "Debe seleccionar un cliente.");
            model.addAttribute("cotizacion", cotizacion);
            cargarDatosFormulario(model);
            return "cotizacion/formulario";
        }

        Cliente cliente = clienteService.buscarCliente(idCliente);

        if (cliente == null || !Boolean.TRUE.equals(cliente.getActivo())) {
            model.addAttribute("error",
                    "El cliente seleccionado no está disponible.");
            model.addAttribute("cotizacion", cotizacion);
            cargarDatosFormulario(model);
            return "cotizacion/formulario";
        }

        cotizacion.setCliente(cliente);

        if (cotizacion.getObra() != null
                && cotizacion.getObra().getIdObra() != null) {

            Obra obra = obraService.buscarObra(
                    cotizacion.getObra().getIdObra());

            if (obra == null
                    || obra.getCliente() == null
                    || !obra.getCliente().getIdCliente().equals(idCliente)) {
                model.addAttribute("error",
                        "La obra seleccionada no pertenece al cliente.");
                model.addAttribute("cotizacion", cotizacion);
                cargarDatosFormulario(model);
                return "cotizacion/formulario";
            }

            cotizacion.setObra(obra);
        } else {
            cotizacion.setObra(null);
        }

        try {
            Cotizacion guardada =
                    cotizacionService.guardarCotizacion(cotizacion);

            return "redirect:/cotizaciones/" + guardada.getIdCotizacion();
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("cotizacion", cotizacion);
            cargarDatosFormulario(model);

            return "cotizacion/formulario";
        }
    }

    @GetMapping("/{idCotizacion}")
    public String ver(
            @PathVariable Long idCotizacion,
            Model model,
            HttpSession session) {

        if (!esAdministrador(session)) {
            return "redirect:/principal";
        }

        Cotizacion cotizacion =
                cotizacionService.buscarCotizacion(idCotizacion);

        if (cotizacion == null) {
            return "redirect:/cotizaciones";
        }

        model.addAttribute("cotizacion", cotizacion);
        return "cotizacion/detalle";
    }
        @PostMapping("/{idCotizacion}/enviar")
    public String enviar(
            @PathVariable Long idCotizacion,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!esAdministrador(session)) {
            return "redirect:/principal";
        }

        Cotizacion cotizacion =
                cotizacionService.buscarCotizacion(idCotizacion);

        if (cotizacion == null) {
            return "redirect:/cotizaciones";
        }

        String correoCliente = cotizacion.getCliente().getCorreo();

        if (correoCliente == null || correoCliente.isBlank()) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "El cliente no tiene un correo registrado.");
            return "redirect:/cotizaciones/" + idCotizacion;
        }

        StringBuilder contenido = new StringBuilder();

        contenido.append("<h2>Cotización #")
                .append(cotizacion.getIdCotizacion())
                .append("</h2>");

        contenido.append("<p><strong>Cliente:</strong> ")
                .append(HtmlUtils.htmlEscape(
                        cotizacion.getCliente().getNombre()))
                .append("</p>");

        contenido.append("<p><strong>Fecha:</strong> ")
                .append(cotizacion.getFechaCreacion())
                .append("</p>");

        contenido.append("<p><strong>Estado:</strong> ")
                .append(HtmlUtils.htmlEscape(cotizacion.getEstado()))
                .append("</p>");

        contenido.append("<table border='1' cellpadding='6' ")
                .append("cellspacing='0'>")
                .append("<tr><th>Descripción</th><th>Cantidad</th>")
                .append("<th>Precio unitario</th><th>Subtotal</th></tr>");

        for (DetalleCotizacion detalle : cotizacion.getDetalles()) {
            contenido.append("<tr><td>")
                    .append(HtmlUtils.htmlEscape(detalle.getDescripcion()))
                    .append("</td><td>")
                    .append(detalle.getCantidad())
                    .append("</td><td>₡")
                    .append(detalle.getPrecioUnitario())
                    .append("</td><td>₡")
                    .append(detalle.getSubTotal())
                    .append("</td></tr>");
        }

        contenido.append("</table>");
        contenido.append("<h3>Total: ₡")
                .append(cotizacion.getTotal())
                .append("</h3>");

        try {
            correoService.enviarCorreoHtml(
                    correoCliente,
                    "Cotización #" + cotizacion.getIdCotizacion(),
                    contenido.toString());

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "La cotización se envió al correo del cliente.");
        } catch (MessagingException e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se pudo enviar el correo. Revise la configuración SMTP.");
        }

        return "redirect:/cotizaciones/" + idCotizacion;
    }
}