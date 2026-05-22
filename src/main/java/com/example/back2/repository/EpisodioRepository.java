package com.example.back2.repository;

import com.example.back2.model.Episodio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface EpisodioRepository extends JpaRepository<Episodio, Long> {

    List<Episodio> findByTemporadaContenidoTmdbIdAndTemporadaNumeroTemporadaOrderByNumeroEpisodio(Long tmdbId, Integer numeroTemporada);

    Optional<Episodio> findByTemporadaIdAndNumeroEpisodio(Long temporadaId, Integer numeroEpisodio);
}
