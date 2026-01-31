package com.example.leads.controller;

import com.example.leads.model.Lead.EstadoLead;
import com.example.leads.service.LeadService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthController {

    private final LeadService leadService;

    public AuthController(LeadService leadService) {
        this.leadService = leadService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        // Estadísticas generales
        long totalLeads = leadService.contarTotal();
        long nuevos = leadService.contarPorEstado(EstadoLead.NUEVO);
        long contactados = leadService.contarPorEstado(EstadoLead.CONTACTADO);
        long calificados = leadService.contarPorEstado(EstadoLead.CALIFICADO);
        long descartados = leadService.contarPorEstado(EstadoLead.DESCARTADO);

        model.addAttribute("totalLeads", totalLeads);
        model.addAttribute("nuevos", nuevos);
        model.addAttribute("contactados", contactados);
        model.addAttribute("calificados", calificados);
        model.addAttribute("descartados", descartados);
        model.addAttribute("username", userDetails.getUsername());
        model.addAttribute("ultimosLeads", leadService.obtenerUltimos(5));

        return "dashboard";
    }
}
