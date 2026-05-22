package com.example.back2.service;

import com.example.back2.dto.RegistroDTO;
import com.example.back2.dto.UsuarioDTO;
import com.example.back2.model.Usuario;
import com.example.back2.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;


@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository repo;

    @Autowired
    private FabricaUsuarioService fabrica;

    @Autowired
    private PasswordEncoder passwordEncoder;


    public UsuarioDTO registrar(RegistroDTO dto) {
        validarRegistro(dto);

        if (repo.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Ya existe un usuario con ese nombre.");
        }
        if (repo.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Ya existe un usuario con ese correo.");
        }

        UsuarioDTO usuarioDTO = new UsuarioDTO();
        usuarioDTO.setUsername(dto.getUsername());
        usuarioDTO.setEmail(dto.getEmail());
        usuarioDTO.setAvatar(dto.getAvatar());

        Usuario usuario = fabrica.createUsuario(usuarioDTO);
        // Encriptar la contraseña antes de guardar
        usuario.setPassword(passwordEncoder.encode(dto.getPassword()));

        Usuario guardado = repo.save(usuario);
        return fabrica.createUsuarioDTO(guardado);
    }


    public UsuarioDTO getPerfil(String username) {
        Usuario usuario = findEntityByUsername(username);
        if (usuario == null) {
            return null;
        }
        return fabrica.createUsuarioDTO(usuario);
    }


    public Usuario findEntityByUsername(String username) {
        return repo.findByUsername(username).orElse(null);
    }


    public Usuario findEntityByLogin(String login) {
        Usuario usuario = repo.findByUsername(login).orElse(null);
        if (usuario != null) {
            return usuario;
        }
        return repo.findByEmail(login).orElse(null);
    }


    private void validarRegistro(RegistroDTO dto) {
        if (dto == null || !StringUtils.hasText(dto.getUsername()) || !StringUtils.hasText(dto.getEmail())
                || !StringUtils.hasText(dto.getPassword())) {
            throw new IllegalArgumentException("Username, email y password son obligatorios.");
        }
    }
}
