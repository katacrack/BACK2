package com.example.back2.service;

import com.example.back2.dto.ContenidoDTO;
import com.example.back2.model.Contenido;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
public class FabricaContenidoService {

    public Contenido createContenido(ContenidoDTO dto) {
        return new Contenido(dto);
    }

    public ContenidoDTO createContenidoDTO(Contenido entidad) {
        return new ContenidoDTO(entidad);
    }

    public List<ContenidoDTO> crearContenidosDTO(List<Contenido> lista) {
        return lista.stream()
                .map(this::createContenidoDTO)
                .collect(Collectors.toList());
    }
}
