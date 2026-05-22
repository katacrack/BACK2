package com.example.back2.repository;

import com.example.back2.model.EstadisticaMensual;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface EstadisticaMensualRepository extends JpaRepository<EstadisticaMensual, Long> {

    Optional<EstadisticaMensual> findByUsuarioIdAndMesAndAño(Long usuarioId, Integer mes, Integer año);

    List<EstadisticaMensual> findByUsuarioIdOrderByAñoDescMesDesc(Long usuarioId);
}
