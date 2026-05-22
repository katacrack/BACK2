package com.example.back2.service;

import com.example.back2.dto.EpisodioDTO;
import com.example.back2.model.Episodio;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
public class FabricaEpisodioService {

    public Episodio createEpisodio(EpisodioDTO dto) {
        return new Episodio(dto);
    }

    public EpisodioDTO createEpisodioDTO(Episodio entidad) {
        return new EpisodioDTO(entidad);
    }

    public List<EpisodioDTO> crearEpisodiosDTO(List<Episodio> lista) {
        return lista.stream()
                .map(this::createEpisodioDTO)
                .collect(Collectors.toList());
    }
}
