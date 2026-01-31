package com.example.leads.service;

import com.example.leads.model.Lead;
import com.example.leads.model.Lead.EstadoLead;
import com.example.leads.repository.LeadRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LeadServiceTest {

    @Mock
    private LeadRepository leadRepository;

    @InjectMocks
    private LeadService leadService;

    private Lead lead;

    @BeforeEach
    void setUp() {
        lead = new Lead();
        lead.setId(1L);
        lead.setNombre("Cliente Test");
        lead.setEstado(EstadoLead.NUEVO);
    }

    @Test
    @DisplayName("Should save a lead successfully")
    void testGuardar() {
        when(leadRepository.save(any(Lead.class))).thenReturn(lead);

        Lead savedLead = leadService.guardar(lead);

        assertNotNull(savedLead);
        assertEquals("Cliente Test", savedLead.getNombre());
        verify(leadRepository).save(lead);
    }

    @Test
    @DisplayName("Should return all leads")
    void testObtenerTodos() {
        when(leadRepository.findAllByOrderByFechaRegistroDesc()).thenReturn(Arrays.asList(lead));

        List<Lead> leads = leadService.obtenerTodos();

        assertFalse(leads.isEmpty());
        assertEquals(1, leads.size());
        verify(leadRepository).findAllByOrderByFechaRegistroDesc();
    }

    @Test
    @DisplayName("Should find lead by ID")
    void testObtenerPorId_Found() {
        when(leadRepository.findById(1L)).thenReturn(Optional.of(lead));

        Optional<Lead> foundLead = leadService.obtenerPorId(1L);

        assertTrue(foundLead.isPresent());
        assertEquals(1L, foundLead.get().getId());
    }

    @Test
    @DisplayName("Should update lead status")
    void testActualizarEstado() {
        when(leadRepository.findById(1L)).thenReturn(Optional.of(lead));
        when(leadRepository.save(any(Lead.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Lead updatedLead = leadService.actualizarEstado(1L, EstadoLead.CONTACTADO);

        assertEquals(EstadoLead.CONTACTADO, updatedLead.getEstado());
        verify(leadRepository).findById(1L);
        verify(leadRepository).save(lead);
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent lead")
    void testActualizarEstado_NotFound() {
        when(leadRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            leadService.actualizarEstado(99L, EstadoLead.CONTACTADO);
        });
    }
}
