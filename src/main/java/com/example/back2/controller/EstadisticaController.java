package com.example.back2.controller;

import com.example.back2.dto.EstadisticaMensualDTO;
import com.example.back2.model.Usuario;
import com.example.back2.service.EstadisticaMensualService;
import com.example.back2.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador para la gestión de estadísticas de usuario.
 */
@RestController
@RequestMapping("/api/estadisticas")
public class EstadisticaController {

    @Autowired
    private EstadisticaMensualService service;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/mensuales")
    public ResponseEntity<List<EstadisticaMensualDTO>> getEstadisticasMensuales(Authentication authentication) {
        Usuario usuario = usuarioService.findEntityByUsername(authentication.getName());
        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(service.getEstadisticasMensuales(usuario));
    }
}
