package com.example.back2.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@Entity
@Table(name = "monthly_stats")
public class EstadisticaMensual {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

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
}
