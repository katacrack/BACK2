package com.example.back2.model;

import com.example.back2.dto.UserContentDTO;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@Entity
@Table(
        name = "user_content",
        uniqueConstraints = @UniqueConstraint(columnNames = {"usuario_id", "contenido_id"})
)
public class UserContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "contenido_id")
    private Contenido contenido;

    private boolean favorito;
    private boolean porVer;
    private boolean visto;
    private Double valoracionPersonal;
    private String fechaVisualizacion;
    private String fechaFavorito;
    private String fechaVisto;

    @Column(length = 2000)
    private String resena;

    public UserContent(UserContentDTO dto) {
        this.id = dto.getId();
        this.favorito = dto.isFavorito();
        this.porVer = dto.isPorVer();
        this.visto = dto.isVisto();
        this.valoracionPersonal = dto.getValoracionPersonal();
        this.fechaVisualizacion = dto.getFechaVisualizacion();
        this.fechaFavorito = dto.getFechaFavorito();
        this.fechaVisto = dto.getFechaVisto();
        this.resena = dto.getResena();
    }
}
