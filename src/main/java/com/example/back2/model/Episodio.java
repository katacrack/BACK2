package com.example.back2.model;

import com.example.back2.dto.EpisodioDTO;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@Entity
@Table(name = "episodes")
public class Episodio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "temporada_id")
    private Temporada temporada;

    private Integer numeroEpisodio;
    private String nombre;
    private String fechaEmision;

    @Column(length = 2000)
    private String descripcion;

    private Integer duracion;

    public Episodio(EpisodioDTO dto) {
        this.id = dto.getId();
        this.numeroEpisodio = dto.getNumeroEpisodio();
        this.nombre = dto.getNombre();
        this.fechaEmision = dto.getFechaEmision();
        this.descripcion = dto.getDescripcion();
        this.duracion = dto.getDuracion();
    }
}
