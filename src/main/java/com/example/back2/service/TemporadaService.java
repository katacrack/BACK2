package com.example.back2.service;

import com.example.back2.dto.TemporadaDTO;
import com.example.back2.model.Contenido;
import com.example.back2.model.Temporada;
import com.example.back2.repository.TemporadaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;


@Service
public class TemporadaService {

    @Autowired
    private TemporadaRepository repo;

    @Autowired
    private FabricaTemporadaService fabrica;

    public List<TemporadaDTO> saveAll(Contenido contenido, List<TemporadaDTO> listaDto) {
        if (contenido == null || listaDto == null) {
            return Collections.emptyList();
        }

        for (TemporadaDTO dto : listaDto) {
            Temporada temporada = repo.findByContenidoIdAndNumeroTemporada(contenido.getId(), dto.getNumeroTemporada())
                    .orElse(fabrica.createTemporada(dto));

            temporada.setContenido(contenido);
            temporada.setNumeroTemporada(dto.getNumeroTemporada());
            temporada.setNombre(dto.getNombre());
            temporada.setFechaEstreno(dto.getFechaEstreno());
            temporada.setNumeroEpisodios(dto.getNumeroEpisodios());
            temporada.setDescripcion(dto.getDescripcion());
            temporada.setPosterPath(dto.getPosterPath());

            repo.save(temporada);
        }

        return findByTmdbIdSerie(contenido.getTmdbId());
    }

    public List<TemporadaDTO> findByTmdbIdSerie(Long tmdbId) {
        return fabrica.crearTemporadasDTO(repo.findByContenidoTmdbIdOrderByNumeroTemporada(tmdbId));
    }

    public Temporada findEntityByTmdbIdSerieAndNumero(Long tmdbId, Integer numeroTemporada) {
        return repo.findByContenidoTmdbIdAndNumeroTemporada(tmdbId, numeroTemporada).orElse(null);
    }
}
