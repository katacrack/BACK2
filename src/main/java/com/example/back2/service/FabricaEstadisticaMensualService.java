package com.example.back2.service;

import com.example.back2.dto.EstadisticaMensualDTO;
import com.example.back2.model.EstadisticaMensual;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
public class FabricaEstadisticaMensualService {

    public EstadisticaMensualDTO createEstadisticaMensualDTO(EstadisticaMensual entidad) {
        return new EstadisticaMensualDTO(entidad);
    }

    public List<EstadisticaMensualDTO> crearEstadisticasMensualesDTO(List<EstadisticaMensual> lista) {
        return lista.stream()
                .map(this::createEstadisticaMensualDTO)
                .collect(Collectors.toList());
    }
}
