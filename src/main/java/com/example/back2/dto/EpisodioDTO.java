package com.example.back2.dto;

import com.example.back2.model.Episodio;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class EpisodioDTO {

    private Long id;
    private Integer numeroEpisodio;
    private String nombre;
    private String fechaEmision;
    private String descripcion;
    private Integer duracion;

    public EpisodioDTO(Episodio entidad) {
        this.id = entidad.getId();
        this.numeroEpisodio = entidad.getNumeroEpisodio();
        this.nombre = entidad.getNombre();
        this.fechaEmision = entidad.getFechaEmision();
        this.descripcion = entidad.getDescripcion();
        this.duracion = entidad.getDuracion();
    }
}
