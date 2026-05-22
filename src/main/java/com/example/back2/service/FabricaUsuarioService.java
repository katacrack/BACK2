package com.example.back2.service;

import com.example.back2.dto.UsuarioDTO;
import com.example.back2.model.Usuario;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
public class FabricaUsuarioService {

    public Usuario createUsuario(UsuarioDTO dto) {
        return new Usuario(dto);
    }

    public UsuarioDTO createUsuarioDTO(Usuario entidad) {
        return new UsuarioDTO(entidad);
    }

    public List<UsuarioDTO> crearUsuariosDTO(List<Usuario> lista) {
        return lista.stream()
                .map(this::createUsuarioDTO)
                .collect(Collectors.toList());
    }
}
