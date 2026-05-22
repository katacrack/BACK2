package com.example.back2.repository;

import com.example.back2.model.Contenido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface ContenidoRepository extends JpaRepository<Contenido, Long> {

    Optional<Contenido> findByTmdbIdAndTipo(Long tmdbId, String tipo);
}
