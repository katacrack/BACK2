package com.example.back2.dto;

import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class EstadoContenidoDTO {

    private Boolean favorito;
    private Boolean porVer;
    private Boolean visto;
    private Double valoracionPersonal;
    private String resena;
    private String fechaFavorito;
    private String fechaVisto;
}
