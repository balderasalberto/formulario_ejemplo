package com.example.leads.service;

import com.example.leads.model.Lead;
import com.example.leads.model.Lead.EstadoLead;
import com.example.leads.repository.LeadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class LeadService {

    private final LeadRepository leadRepository;

    public LeadService(LeadRepository leadRepository) {
        this.leadRepository = leadRepository;
    }

    public Lead guardar(Lead lead) {
        return leadRepository.save(lead);
    }

    @Transactional(readOnly = true)
    public List<Lead> obtenerTodos() {
        return leadRepository.findAllByOrderByFechaRegistroDesc();
    }

    @Transactional(readOnly = true)
    public Optional<Lead> obtenerPorId(Long id) {
        return leadRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Lead> obtenerPorEstado(EstadoLead estado) {
        return leadRepository.findByEstado(estado);
    }

    @Transactional(readOnly = true)
    public List<Lead> buscarPorNombre(String nombre) {
        return leadRepository.findByNombreContainingIgnoreCase(nombre);
    }

    public Lead actualizarEstado(Long id, EstadoLead nuevoEstado) {
        Lead lead = leadRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lead no encontrado con id: " + id));
        lead.setEstado(nuevoEstado);
        return leadRepository.save(lead);
    }

    public void eliminar(Long id) {
        leadRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public boolean existeEmail(String email) {
        return leadRepository.existsByEmail(email);
    }

    @Transactional(readOnly = true)
    public long contarTotal() {
        return leadRepository.count();
    }

    @Transactional(readOnly = true)
    public long contarPorEstado(EstadoLead estado) {
        return leadRepository.countByEstado(estado);
    }

    @Transactional(readOnly = true)
    public List<Lead> obtenerUltimos(int cantidad) {
        return leadRepository
                .findByOrderByFechaRegistroDesc(org.springframework.data.domain.PageRequest.of(0, cantidad));
    }
}
