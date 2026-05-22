package com.example.back2.repository;

import com.example.back2.model.Temporada;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface TemporadaRepository extends JpaRepository<Temporada, Long> {

    List<Temporada> findByContenidoTmdbIdOrderByNumeroTemporada(Long tmdbId);

    Optional<Temporada> findByContenidoTmdbIdAndNumeroTemporada(Long tmdbId, Integer numeroTemporada);

    Optional<Temporada> findByContenidoIdAndNumeroTemporada(Long contenidoId, Integer numeroTemporada);
}
