package com.example.back2.service;

import com.example.back2.dto.TemporadaDTO;
import com.example.back2.model.Temporada;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
public class FabricaTemporadaService {

    public Temporada createTemporada(TemporadaDTO dto) {
        return new Temporada(dto);
    }

    public TemporadaDTO createTemporadaDTO(Temporada entidad) {
        return new TemporadaDTO(entidad);
    }

    public List<TemporadaDTO> crearTemporadasDTO(List<Temporada> lista) {
        return lista.stream()
                .map(this::createTemporadaDTO)
                .collect(Collectors.toList());
    }
}
