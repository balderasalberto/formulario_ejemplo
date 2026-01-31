package com.example.leads.controller;

import com.example.leads.model.Lead;
import com.example.leads.model.Lead.EstadoLead;
import com.example.leads.service.LeadService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LeadController {

    private final LeadService leadService;

    public LeadController(LeadService leadService) {
        this.leadService = leadService;
    }

    @GetMapping("/")
    public String mostrarFormulario(Model model) {
        model.addAttribute("lead", new Lead());
        return "index";
    }

    @PostMapping("/leads")
    public String crearLead(@Valid @ModelAttribute("lead") Lead lead,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {
        if (result.hasErrors()) {
            return "index";
        }

        if (leadService.existeEmail(lead.getEmail())) {
            result.rejectValue("email", "error.lead", "Este email ya está registrado");
            return "index";
        }

        leadService.guardar(lead);
        redirectAttributes.addFlashAttribute("mensaje", "¡Gracias! Tu información ha sido registrada exitosamente.");
        redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        return "redirect:/exito";
    }

    @GetMapping("/exito")
    public String mostrarExito() {
        return "exito";
    }

    @GetMapping("/leads")
    public String listarLeads(@RequestParam(required = false) String estado, Model model) {
        if (estado != null && !estado.isEmpty()) {
            try {
                EstadoLead estadoLead = EstadoLead.valueOf(estado.toUpperCase());
                model.addAttribute("leads", leadService.obtenerPorEstado(estadoLead));
            } catch (IllegalArgumentException e) {
                model.addAttribute("leads", leadService.obtenerTodos());
            }
        } else {
            model.addAttribute("leads", leadService.obtenerTodos());
        }
        model.addAttribute("estados", EstadoLead.values());
        model.addAttribute("estadoSeleccionado", estado);
        model.addAttribute("totalLeads", leadService.contarTotal());
        return "leads-list";
    }

    @GetMapping("/leads/{id}")
    public String verLead(@PathVariable Long id, Model model) {
        return leadService.obtenerPorId(id)
                .map(lead -> {
                    model.addAttribute("lead", lead);
                    model.addAttribute("estados", EstadoLead.values());
                    return "lead-detalle";
                })
                .orElse("redirect:/leads");
    }

    @PostMapping("/leads/{id}/estado")
    public String actualizarEstado(@PathVariable Long id,
            @RequestParam EstadoLead estado,
            RedirectAttributes redirectAttributes) {
        leadService.actualizarEstado(id, estado);
        redirectAttributes.addFlashAttribute("mensaje", "Estado actualizado correctamente");
        redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        return "redirect:/leads/" + id;
    }

    @PostMapping("/leads/{id}/eliminar")
    public String eliminarLead(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        leadService.eliminar(id);
        redirectAttributes.addFlashAttribute("mensaje", "Lead eliminado correctamente");
        redirectAttributes.addFlashAttribute("tipoMensaje", "success");
        return "redirect:/leads";
    }
}
