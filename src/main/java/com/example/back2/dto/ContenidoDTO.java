package com.example.back2.dto;

import com.example.back2.model.Contenido;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;


@Data
@NoArgsConstructor
public class ContenidoDTO {

    private Long id;
    private Long tmdbId;
    private String tipo;
    private String titulo;
    private String tituloOriginal;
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
    private String nombreGenero;
    private boolean favorito;
    private boolean porVer;
    private boolean visto;
    private Double valoracionPersonal;
    private String fechaVisualizacion;
    private String resena;
    private List<TemporadaDTO> temporadas;

    public ContenidoDTO(Contenido entidad) {
        this.id = entidad.getId();
        this.tmdbId = entidad.getTmdbId();
        this.tipo = entidad.getTipo();
        this.titulo = entidad.getTitulo();
        this.tituloOriginal = entidad.getTituloOriginal();
        this.descripcion = entidad.getDescripcion();
        this.fechaEstreno = entidad.getFechaEstreno();
        this.idiomaOriginal = entidad.getIdiomaOriginal();
        this.valoracionMedia = entidad.getValoracionMedia();
        this.popularidad = entidad.getPopularidad();
        this.posterPath = entidad.getPosterPath();
        this.imagenPrincipal = entidad.getImagenPrincipal();
        this.numeroTemporadas = entidad.getNumeroTemporadas();
        this.numeroEpisodios = entidad.getNumeroEpisodios();
        this.generoId = entidad.getGeneroId();
    }
}
