package com.example.back2.service;

import com.example.back2.dto.UserContentDTO;
import com.example.back2.model.UserContent;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
public class FabricaUserContentService {

    public UserContent createUserContent(UserContentDTO dto) {
        return new UserContent(dto);
    }

    public UserContentDTO createUserContentDTO(UserContent entidad) {
        return new UserContentDTO(entidad);
    }

    public List<UserContentDTO> crearUserContentDTO(List<UserContent> lista) {
        return lista.stream()
                .map(this::createUserContentDTO)
                .collect(Collectors.toList());
    }
}
