package com.example.back2.dto;

import com.example.back2.model.EstadisticaMensual;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class EstadisticaMensualDTO {

    private Long id;
    private Long usuarioId;
    private Integer mes;
    private Integer año;

    private String tituloMejorValorado;
    private Long mejorValoradoTmdbId;
    private String mejorValoradoTipo;

    private String ultimoVisto;
    private Long ultimoVistoTmdbId;
    private String ultimoVistoTipo;

    private String ultimoFavorito;
    private Long ultimoFavoritoTmdbId;
    private String ultimoFavoritoTipo;

    private Integer titulosVistos;
    private String tituloPeorValorado;
    private Long peorValoradoTmdbId;
    private String peorValoradoTipo;

    private Double valoracionMedia;

    private String generoMasVisto;
    private Integer generoMasVistoId;

    private String generoMejorValorado;
    private Integer generoMejorValoradoId;

    private String generoPeorValorado;
    private Integer generoPeorValoradoId;

    private Integer numeroTitulosFavoritos;

    public EstadisticaMensualDTO(EstadisticaMensual entidad) {
        this.id = entidad.getId();
        this.usuarioId = entidad.getUsuario().getId();
        this.mes = entidad.getMes();
        this.año = entidad.getAño();
        this.tituloMejorValorado = entidad.getTituloMejorValorado();
        this.mejorValoradoTmdbId = entidad.getMejorValoradoTmdbId();
        this.mejorValoradoTipo = entidad.getMejorValoradoTipo();
        this.ultimoVisto = entidad.getUltimoVisto();
        this.ultimoVistoTmdbId = entidad.getUltimoVistoTmdbId();
        this.ultimoVistoTipo = entidad.getUltimoVistoTipo();
        this.ultimoFavorito = entidad.getUltimoFavorito();
        this.ultimoFavoritoTmdbId = entidad.getUltimoFavoritoTmdbId();
        this.ultimoFavoritoTipo = entidad.getUltimoFavoritoTipo();
        this.titulosVistos = entidad.getTitulosVistos();
        this.tituloPeorValorado = entidad.getTituloPeorValorado();
        this.peorValoradoTmdbId = entidad.getPeorValoradoTmdbId();
        this.peorValoradoTipo = entidad.getPeorValoradoTipo();
        this.valoracionMedia = entidad.getValoracionMedia();
        this.generoMasVisto = entidad.getGeneroMasVisto();
        this.generoMasVistoId = entidad.getGeneroMasVistoId();
        this.generoMejorValorado = entidad.getGeneroMejorValorado();
        this.generoMejorValoradoId = entidad.getGeneroMejorValoradoId();
        this.generoPeorValorado = entidad.getGeneroPeorValorado();
        this.generoPeorValoradoId = entidad.getGeneroPeorValoradoId();
        this.numeroTitulosFavoritos = entidad.getNumeroTitulosFavoritos();
    }
}
