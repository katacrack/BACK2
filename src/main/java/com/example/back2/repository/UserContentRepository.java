package com.example.back2.repository;

import com.example.back2.model.UserContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface UserContentRepository extends JpaRepository<UserContent, Long> {

    Optional<UserContent> findByUsuarioIdAndContenidoTmdbIdAndContenidoTipo(Long usuarioId, Long tmdbId, String tipo);

    Optional<UserContent> findByUsuarioIdAndContenidoId(Long usuarioId, Long contenidoId);

    List<UserContent> findByUsuarioId(Long usuarioId);

    List<UserContent> findByUsuarioIdAndFavoritoTrue(Long usuarioId);

    List<UserContent> findByUsuarioIdAndPorVerTrue(Long usuarioId);

    List<UserContent> findByUsuarioIdAndVistoTrue(Long usuarioId);
    
    List<UserContent> findByUsuarioIdAndContenidoGeneroId(Long usuarioId, Integer generoId);
}
