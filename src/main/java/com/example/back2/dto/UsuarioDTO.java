package com.example.back2.dto;

import com.example.back2.model.Usuario;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@NoArgsConstructor
public class UsuarioDTO {

    private Long id;
    private String username;
    private String email;
    private String avatar;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public UsuarioDTO(Usuario entidad) {
        this.id = entidad.getId();
        this.username = entidad.getUsername();
        this.email = entidad.getEmail();
        this.avatar = entidad.getAvatar();
        this.fechaCreacion = entidad.getFechaCreacion();
        this.fechaActualizacion = entidad.getFechaActualizacion();
    }
}
