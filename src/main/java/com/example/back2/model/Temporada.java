package com.example.back2.model;

import com.example.back2.dto.TemporadaDTO;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@Entity
@Table(name = "seasons")
public class Temporada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "contenido_id")
    private Contenido contenido;

    private Integer numeroTemporada;
    private String nombre;
    private String fechaEstreno;
    private Integer numeroEpisodios;

    @Column(length = 2000)
    private String descripcion;

    private String posterPath;

    public Temporada(TemporadaDTO dto) {
        this.id = dto.getId();
        this.numeroTemporada = dto.getNumeroTemporada();
        this.nombre = dto.getNombre();
        this.fechaEstreno = dto.getFechaEstreno();
        this.numeroEpisodios = dto.getNumeroEpisodios();
        this.descripcion = dto.getDescripcion();
        this.posterPath = dto.getPosterPath();
    }
}
