package com.example.leads.service;

import com.example.leads.model.Role;
import com.example.leads.model.User;
import com.example.leads.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private User user;

    @BeforeEach
    void setUp() {
        Role role = new Role("ADMIN");
        role.setId(1L);

        user = new User();
        user.setId(1L);
        user.setEmail("test@leads.com");
        user.setPassword("password");
        user.setActivo(true);
        user.setRoles(new HashSet<>(Collections.singletonList(role)));
    }

    @Test
    @DisplayName("Should load user by email successfully")
    void testLoadUserByUsername_Success() {
        // Arrange
        when(userRepository.findByEmail("test@leads.com")).thenReturn(Optional.of(user));

        // Act
        UserDetails userDetails = customUserDetailsService.loadUserByUsername("test@leads.com");

        // Assert
        assertNotNull(userDetails);
        assertEquals("test@leads.com", userDetails.getUsername());
        assertEquals("password", userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));

        verify(userRepository).findByEmail("test@leads.com");
    }

    @Test
    @DisplayName("Should throw UsernameNotFoundException when user not found")
    void testLoadUserByUsername_NotFound() {
        // Arrange
        when(userRepository.findByEmail("nonexistent@leads.com")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(UsernameNotFoundException.class, () -> {
            customUserDetailsService.loadUserByUsername("nonexistent@leads.com");
        });

        verify(userRepository).findByEmail("nonexistent@leads.com");
    }
}
