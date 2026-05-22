package com.example.back2.model;

import com.example.back2.dto.ContenidoDTO;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@Entity
@Table(name = "content")
public class Contenido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long tmdbId;
    private String tipo;
    private String titulo;
    private String tituloOriginal;

    @Column(length = 2000)
    private String descripcion;

    private String fechaEstreno;
    private String idiomaOriginal;
    private Double valoracionMedia;
    private Double popularidad;
    private String posterPath;
    private String imagenPrincipal;
    private Integer numeroTemporadas;
    private Integer numeroEpisodios;
    private Integer generoId;


    public Contenido(ContenidoDTO dto) {
        this.id = dto.getId();
        this.tmdbId = dto.getTmdbId();
        this.tipo = dto.getTipo();
        this.titulo = dto.getTitulo();
        this.tituloOriginal = dto.getTituloOriginal();
        this.descripcion = dto.getDescripcion();
        this.fechaEstreno = dto.getFechaEstreno();
        this.idiomaOriginal = dto.getIdiomaOriginal();
        this.valoracionMedia = dto.getValoracionMedia();
        this.popularidad = dto.getPopularidad();
        this.posterPath = dto.getPosterPath();
        this.imagenPrincipal = dto.getImagenPrincipal();
        this.numeroTemporadas = dto.getNumeroTemporadas();
        this.numeroEpisodios = dto.getNumeroEpisodios();
        this.generoId = dto.getGeneroId();
    }
}
