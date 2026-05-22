package com.example.back2.dto;

import com.example.back2.model.UserContent;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class UserContentDTO {

    private Long id;
    private Long usuarioId;
    private Long contenidoId;
    private Long tmdbId;
    private String tipo;
    private String titulo;
    private String posterPath;
    private String fechaEstreno;
    private boolean favorito;
    private boolean porVer;
    private boolean visto;
    private Double valoracionPersonal;
    private String fechaVisualizacion;
    private String fechaFavorito;
    private String fechaVisto;
    private String resena;

    public UserContentDTO(UserContent entidad) {
        this.id = entidad.getId();
        this.usuarioId = entidad.getUsuario().getId();
        this.contenidoId = entidad.getContenido().getId();
        this.tmdbId = entidad.getContenido().getTmdbId();
        this.tipo = entidad.getContenido().getTipo();
        this.titulo = entidad.getContenido().getTitulo();
        this.posterPath = entidad.getContenido().getPosterPath();
        this.fechaEstreno = entidad.getContenido().getFechaEstreno();
        this.favorito = entidad.isFavorito();
        this.porVer = entidad.isPorVer();
        this.visto = entidad.isVisto();
        this.valoracionPersonal = entidad.getValoracionPersonal();
        this.fechaVisualizacion = entidad.getFechaVisualizacion();
        this.fechaFavorito = entidad.getFechaFavorito();
        this.fechaVisto = entidad.getFechaVisto();
        this.resena = entidad.getResena();
    }
}
