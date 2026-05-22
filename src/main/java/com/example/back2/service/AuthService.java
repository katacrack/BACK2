package com.example.back2.service;

import com.example.back2.dto.AuthResponseDTO;
import com.example.back2.dto.LoginDTO;
import com.example.back2.dto.UsuarioDTO;
import com.example.back2.model.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;


@Service
public class AuthService {

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private FabricaUsuarioService fabricaUsuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    public AuthResponseDTO login(LoginDTO dto) {
        if (dto == null || !StringUtils.hasText(dto.getLogin()) || !StringUtils.hasText(dto.getPassword())) {
            throw new IllegalArgumentException("Login y password son obligatorios.");
        }

        Usuario usuario = usuarioService.findEntityByLogin(dto.getLogin());
        if (usuario == null || !passwordEncoder.matches(dto.getPassword(), usuario.getPassword())) {
            throw new IllegalArgumentException("Credenciales incorrectas.");
        }

        String token = jwtService.generateToken(usuario.getUsername());
        UsuarioDTO usuarioDTO = fabricaUsuarioService.createUsuarioDTO(usuario);
        return new AuthResponseDTO(token, usuarioDTO);
    }
}
