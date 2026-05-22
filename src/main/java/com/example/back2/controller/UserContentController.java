package com.example.back2.controller;

import com.example.back2.dto.EstadoContenidoDTO;
import com.example.back2.dto.UserContentDTO;
import com.example.back2.service.UserContentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador para gestionar el contenido personal del usuario (biblioteca).
 */
@RestController
@RequestMapping("/api/mis-contenidos")
public class UserContentController {

    @Autowired
    private UserContentService service;

    @PutMapping("/{tipo}/{tmdbId}")
    public ResponseEntity<UserContentDTO> updateEstado(@PathVariable String tipo, @PathVariable Long tmdbId,
                                                       @RequestBody EstadoContenidoDTO dto,
                                                       Authentication authentication) {
        UserContentDTO actualizado = service.actualizarEstado(authentication.getName(), tipo, tmdbId, dto);
        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizado);
    }

    @GetMapping("/favoritos")
    public ResponseEntity<List<UserContentDTO>> favoritos(Authentication authentication) {
        return ResponseEntity.ok(service.getFavoritos(authentication.getName()));
    }

    @GetMapping("/por-ver")
    public ResponseEntity<List<UserContentDTO>> porVer(Authentication authentication) {
        return ResponseEntity.ok(service.getPorVer(authentication.getName()));
    }

    @GetMapping("/vistos")
    public ResponseEntity<List<UserContentDTO>> vistos(Authentication authentication) {
        return ResponseEntity.ok(service.getVistos(authentication.getName()));
    }

    @GetMapping("/genero/{generoId}")
    public ResponseEntity<List<UserContentDTO>> porGenero(@PathVariable Integer generoId, Authentication authentication) {
        return ResponseEntity.ok(service.getPorGenero(authentication.getName(), generoId));
    }
}
