package com.example.back2.security;

import com.example.back2.model.Usuario;
import com.example.back2.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;


@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UsuarioService usuarioService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioService.findEntityByUsername(username);
        if (usuario == null) {
            throw new UsernameNotFoundException("Usuario no encontrado.");
        }

        return User.withUsername(usuario.getUsername())
                .password(usuario.getPassword())
                .authorities(Collections.emptyList())
                .build();
    }
}
