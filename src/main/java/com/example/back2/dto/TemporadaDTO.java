package com.example.back2.dto;

import com.example.back2.model.Temporada;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class TemporadaDTO {

    private Long id;
    private Integer numeroTemporada;
    private String nombre;
    private String fechaEstreno;
    private Integer numeroEpisodios;
    private String descripcion;
    private String posterPath;

    public TemporadaDTO(Temporada entidad) {
        this.id = entidad.getId();
        this.numeroTemporada = entidad.getNumeroTemporada();
        this.nombre = entidad.getNombre();
        this.fechaEstreno = entidad.getFechaEstreno();
        this.numeroEpisodios = entidad.getNumeroEpisodios();
        this.descripcion = entidad.getDescripcion();
        this.posterPath = entidad.getPosterPath();
    }
}
