package com.example.back2.service;

import com.example.back2.dto.EpisodioDTO;
import com.example.back2.model.Episodio;
import com.example.back2.model.Temporada;
import com.example.back2.repository.EpisodioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;


@Service
public class EpisodioService {

    @Autowired
    private EpisodioRepository repo;

    @Autowired
    private FabricaEpisodioService fabrica;

    public List<EpisodioDTO> saveAll(Temporada temporada, List<EpisodioDTO> listaDto) {
        if (temporada == null || listaDto == null) {
            return Collections.emptyList();
        }

        for (EpisodioDTO dto : listaDto) {
            Episodio episodio = repo.findByTemporadaIdAndNumeroEpisodio(temporada.getId(), dto.getNumeroEpisodio())
                    .orElse(fabrica.createEpisodio(dto));

            episodio.setTemporada(temporada);
            episodio.setNumeroEpisodio(dto.getNumeroEpisodio());
            episodio.setNombre(dto.getNombre());
            episodio.setFechaEmision(dto.getFechaEmision());
            episodio.setDescripcion(dto.getDescripcion());
            episodio.setDuracion(dto.getDuracion());

            repo.save(episodio);
        }

        return findByTmdbIdSerieAndNumeroTemporada(temporada.getContenido().getTmdbId(), temporada.getNumeroTemporada());
    }

    public List<EpisodioDTO> findByTmdbIdSerieAndNumeroTemporada(Long tmdbId, Integer numeroTemporada) {
        return fabrica.crearEpisodiosDTO(
                repo.findByTemporadaContenidoTmdbIdAndTemporadaNumeroTemporadaOrderByNumeroEpisodio(tmdbId, numeroTemporada)
        );
    }
}
