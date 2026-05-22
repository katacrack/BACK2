package com.example.back2.service;

import com.example.back2.dto.ContenidoDTO;
import com.example.back2.dto.EpisodioDTO;
import com.example.back2.dto.TemporadaDTO;
import com.example.back2.model.Contenido;
import com.example.back2.model.Temporada;
import com.example.back2.repository.ContenidoRepository;
import com.example.back2.repository.GeneroRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class ContenidoService {

    @Autowired
    private TmdbService tmdbService;

    @Autowired
    private UserContentService userContentService;

    @Autowired
    private ContenidoRepository contenidoRepository;

    @Autowired
    private FabricaContenidoService fabricaContenidoService;

    @Autowired
    private TemporadaService temporadaService;

    @Autowired
    private EpisodioService episodioService;

    @Autowired
    private GeneroRepository generoRepository;


    public List<ContenidoDTO> buscarPeliculas(String texto, String username) {
        List<ContenidoDTO> lista = tmdbService.buscarPeliculas(texto);
        lista.forEach(item -> {
            poblarNombreGenero(item);
            userContentService.aplicarEstadoUsuario(item, username);
        });
        return lista;
    }


    public List<ContenidoDTO> buscarSeries(String texto, String username) {
        List<ContenidoDTO> lista = tmdbService.buscarSeries(texto);
        lista.forEach(item -> {
            poblarNombreGenero(item);
            userContentService.aplicarEstadoUsuario(item, username);
        });
        return lista;
    }


    public List<ContenidoDTO> getPopulares(String username) {
        List<ContenidoDTO> lista = tmdbService.obtenerPopulares();
        lista.forEach(item -> {
            poblarNombreGenero(item);
            userContentService.aplicarEstadoUsuario(item, username);
        });
        return lista;
    }


    public ContenidoDTO getDetalle(String tipo, Long tmdbId, String username) {
        ContenidoDTO dto = tmdbService.obtenerDetalle(tipo, tmdbId);
        if (dto != null) {
            Contenido contenido = saveContenido(dto);
            if ("serie".equalsIgnoreCase(dto.getTipo()) && dto.getTemporadas() != null) {
                dto.setTemporadas(temporadaService.saveAll(contenido, dto.getTemporadas()));
            }
            userContentService.aplicarEstadoUsuario(dto, username);
        }
        return dto;
    }


    public List<com.example.back2.model.Genero> getGeneros() {
        return generoRepository.findAll();
    }


    public List<ContenidoDTO> getPorGenero(Integer generoId, String username) {
        List<ContenidoDTO> peliculas = tmdbService.obtenerPorGenero("pelicula", generoId);
        List<ContenidoDTO> series = tmdbService.obtenerPorGenero("serie", generoId);

        java.util.List<ContenidoDTO> combinada = new java.util.ArrayList<>();
        combinada.addAll(peliculas);
        combinada.addAll(series);

        combinada.sort((a, b) -> {
            Double popA = a.getPopularidad() != null ? a.getPopularidad() : 0.0;
            Double popB = b.getPopularidad() != null ? b.getPopularidad() : 0.0;
            return popB.compareTo(popA);
        });

        combinada.forEach(item -> {
            poblarNombreGenero(item);
            userContentService.aplicarEstadoUsuario(item, username);
        });

        return combinada;
    }


    public List<TemporadaDTO> getTemporadas(Long tmdbId) {
        ContenidoDTO detalleSerie = tmdbService.obtenerDetalle("serie", tmdbId);
        if (detalleSerie != null) {
            Contenido contenido = saveContenido(detalleSerie);
            if (detalleSerie.getTemporadas() != null) {
                return temporadaService.saveAll(contenido, detalleSerie.getTemporadas());
            }
        }
        return temporadaService.findByTmdbIdSerie(tmdbId);
    }


    public List<EpisodioDTO> getEpisodios(Long tmdbId, Integer numeroTemporada) {
        List<EpisodioDTO> episodiosTmdb = tmdbService.obtenerEpisodios(tmdbId, numeroTemporada);
        if (!episodiosTmdb.isEmpty()) {
            Temporada temporada = temporadaService.findEntityByTmdbIdSerieAndNumero(tmdbId, numeroTemporada);
            if (temporada == null) {
                List<TemporadaDTO> temporadas = getTemporadas(tmdbId);
                if (!temporadas.isEmpty()) {
                    temporada = temporadaService.findEntityByTmdbIdSerieAndNumero(tmdbId, numeroTemporada);
                }
            }
            if (temporada != null) {
                return episodioService.saveAll(temporada, episodiosTmdb);
            }
        }
        return episodioService.findByTmdbIdSerieAndNumeroTemporada(tmdbId, numeroTemporada);
    }


    private void poblarNombreGenero(ContenidoDTO dto) {
        if (dto != null && dto.getNombreGenero() == null && dto.getGeneroId() != null) {
            generoRepository.findById(dto.getGeneroId())
                    .ifPresent(g -> dto.setNombreGenero(g.getNombre()));
        }
    }


    private Contenido saveContenido(ContenidoDTO dto) {
        if (dto == null) {
            return null;
        }

        Contenido contenido = contenidoRepository.findByTmdbIdAndTipo(dto.getTmdbId(), dto.getTipo())
                .orElse(fabricaContenidoService.createContenido(dto));

        contenido.setTmdbId(dto.getTmdbId());
        contenido.setTipo(dto.getTipo());
        contenido.setTitulo(dto.getTitulo());
        contenido.setTituloOriginal(dto.getTituloOriginal());
        contenido.setDescripcion(dto.getDescripcion());
        contenido.setFechaEstreno(dto.getFechaEstreno());
        contenido.setIdiomaOriginal(dto.getIdiomaOriginal());
        contenido.setValoracionMedia(dto.getValoracionMedia());
        contenido.setPopularidad(dto.getPopularidad());
        contenido.setPosterPath(dto.getPosterPath());
        contenido.setImagenPrincipal(dto.getImagenPrincipal());
        contenido.setNumeroTemporadas(dto.getNumeroTemporadas());
        contenido.setNumeroEpisodios(dto.getNumeroEpisodios());
        contenido.setGeneroId(dto.getGeneroId());

        Contenido guardado = contenidoRepository.save(contenido);
        poblarNombreGenero(dto);
        
        return guardado;
    }
}
