package com.example.leads.repository;

import com.example.leads.model.Lead;
import com.example.leads.model.Lead.EstadoLead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeadRepository extends JpaRepository<Lead, Long> {

    List<Lead> findByEstado(EstadoLead estado);

    List<Lead> findByNombreContainingIgnoreCase(String nombre);

    List<Lead> findByEmailContainingIgnoreCase(String email);

    List<Lead> findAllByOrderByFechaRegistroDesc();

    boolean existsByEmail(String email);

    long countByEstado(EstadoLead estado);

    // Usamos Pageable para limitar la cantidad de resultados dinámicamente
    List<Lead> findByOrderByFechaRegistroDesc(org.springframework.data.domain.Pageable pageable);
}
