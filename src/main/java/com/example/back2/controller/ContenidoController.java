package com.example.back2.controller;

import com.example.back2.dto.ContenidoDTO;
import com.example.back2.dto.EpisodioDTO;
import com.example.back2.dto.TemporadaDTO;
import com.example.back2.service.ContenidoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador para la exploración y búsqueda de contenido general (películas y series).
 */
@RestController
@RequestMapping("/api/contenidos")
public class ContenidoController {

    @Autowired
    private ContenidoService service;

    @GetMapping("/populares")
    public ResponseEntity<List<ContenidoDTO>> getPopulares(Authentication authentication) {
        return ResponseEntity.ok(service.getPopulares(authentication.getName()));
    }

    @GetMapping("/buscar/peliculas")
    public ResponseEntity<List<ContenidoDTO>> buscarPeliculas(@RequestParam String texto, Authentication authentication) {
        return ResponseEntity.ok(service.buscarPeliculas(texto, authentication.getName()));
    }

    @GetMapping("/buscar/series")
    public ResponseEntity<List<ContenidoDTO>> buscarSeries(@RequestParam String texto, Authentication authentication) {
        return ResponseEntity.ok(service.buscarSeries(texto, authentication.getName()));
    }

    @GetMapping("/generos")
    public ResponseEntity<List<com.example.back2.model.Genero>> getGeneros() {
        return ResponseEntity.ok(service.getGeneros());
    }

    @GetMapping("/genero/{generoId}")
    public ResponseEntity<List<ContenidoDTO>> getPorGenero(@PathVariable Integer generoId, Authentication authentication) {
        return ResponseEntity.ok(service.getPorGenero(generoId, authentication.getName()));
    }

    @GetMapping("/{tipo}/{tmdbId}")
    public ResponseEntity<ContenidoDTO> getDetalle(@PathVariable String tipo, @PathVariable Long tmdbId,
                                                   Authentication authentication) {
        ContenidoDTO dto = service.getDetalle(tipo, tmdbId, authentication.getName());
        if (dto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/series/{tmdbId}/temporadas")
    public ResponseEntity<List<TemporadaDTO>> getTemporadas(@PathVariable Long tmdbId) {
        return ResponseEntity.ok(service.getTemporadas(tmdbId));
    }

    @GetMapping("/series/{tmdbId}/temporadas/{numeroTemporada}/episodios")
    public ResponseEntity<List<EpisodioDTO>> getEpisodios(@PathVariable Long tmdbId,
                                                          @PathVariable Integer numeroTemporada) {
        return ResponseEntity.ok(service.getEpisodios(tmdbId, numeroTemporada));
    }
}
