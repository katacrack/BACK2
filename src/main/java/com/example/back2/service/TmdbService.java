package com.example.back2.service;

import com.example.back2.dto.ContenidoDTO;
import com.example.back2.dto.EpisodioDTO;
import com.example.back2.dto.TemporadaDTO;
import com.example.back2.model.Genero;
import com.example.back2.repository.GeneroRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;


@Service
public class TmdbService {

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private GeneroRepository generoRepository;

    @Value("${tmdb.base-url}")
    private String baseUrl;

    @Value("${tmdb.api.key}")
    private String apiKey;


    @PostConstruct
    public void init() {
        cargarGeneros();
    }


    private void cargarGeneros() {
        try {
            Map<String, Object> generosPeliculas = callTmdb("/genre/movie/list", Map.of("language", "es-ES"));
            procesarGeneros(generosPeliculas);

            Map<String, Object> generosSeries = callTmdb("/genre/tv/list", Map.of("language", "es-ES"));
            procesarGeneros(generosSeries);
        } catch (Exception e) {
            System.err.println("Error al cargar géneros de TMDB: " + e.getMessage());
        }
    }


    @SuppressWarnings("unchecked")
    private void procesarGeneros(Map<String, Object> respuesta) {
        if (respuesta == null || !respuesta.containsKey("genres")) return;
        List<Map<String, Object>> genres = (List<Map<String, Object>>) respuesta.get("genres");
        for (Map<String, Object> g : genres) {
            Integer id = toInteger(g.get("id"));
            String nombre = toStringValue(g.get("name"));
            if (id != null && nombre != null) {
                if (!generoRepository.existsById(id)) {
                    generoRepository.save(new Genero(id, nombre));
                }
            }
        }
    }


    public List<ContenidoDTO> buscarPeliculas(String texto) {
        Map<String, Object> respuesta = callTmdb("/search/movie", Map.of(
                "language", "es-ES",
                "query", texto
        ));
        return extraerResultados(respuesta, "pelicula");
    }


    public List<ContenidoDTO> buscarSeries(String texto) {
        Map<String, Object> respuesta = callTmdb("/search/tv", Map.of(
                "language", "es-ES",
                "query", texto
        ));
        return extraerResultados(respuesta, "serie");
    }


    public List<ContenidoDTO> obtenerPopulares() {
        Map<String, Object> respuesta = callTmdb("/trending/all/day", Map.of(
                "language", "es-ES"
        ));
        return extraerResultados(respuesta, null);
    }


    public ContenidoDTO obtenerDetalle(String tipo, Long tmdbId) {
        String tipoTmdb = convertirTipoATmdb(tipo);
        Map<String, Object> respuesta = callTmdb("/" + tipoTmdb + "/" + tmdbId, Map.of(
                "language", "es-ES"
        ));
        if (respuesta == null || respuesta.isEmpty()) {
            return null;
        }
        return mapearDetalle(respuesta, tipo);
    }


    public List<ContenidoDTO> obtenerPorGenero(String tipo, Integer generoId) {
        Map<String, String> params = new java.util.HashMap<>();
        params.put("language", "es-ES");
        params.put("with_genres", String.valueOf(generoId));
        params.put("sort_by", "popularity.desc");

        String path = "/discover/" + convertirTipoATmdb(tipo);
        Map<String, Object> respuesta = callTmdb(path, params);
        return extraerResultados(respuesta, tipo);
    }

    public List<TemporadaDTO> obtenerTemporadas(Long tmdbId) {
        ContenidoDTO detalle = obtenerDetalle("serie", tmdbId);
        if (detalle == null || detalle.getTemporadas() == null) {
            return Collections.emptyList();
        }
        return detalle.getTemporadas();
    }

    public List<EpisodioDTO> obtenerEpisodios(Long tmdbId, Integer numeroTemporada) {
        Map<String, Object> respuesta = callTmdb("/tv/" + tmdbId + "/season/" + numeroTemporada, Map.of(
                "language", "es-ES"
        ));
        if (respuesta == null || respuesta.isEmpty()) {
            return Collections.emptyList();
        }
        Object episodesObject = respuesta.get("episodes");
        if (!(episodesObject instanceof List<?> episodes)) {
            return Collections.emptyList();
        }

        List<EpisodioDTO> lista = new ArrayList<>();
        for (Object item : episodes) {
            if (item instanceof Map<?, ?> episodioMap) {
                EpisodioDTO episodioDTO = new EpisodioDTO();
                episodioDTO.setNumeroEpisodio(toInteger(episodioMap.get("episode_number")));
                episodioDTO.setNombre(toStringValue(episodioMap.get("name")));
                episodioDTO.setFechaEmision(toStringValue(episodioMap.get("air_date")));
                episodioDTO.setDescripcion(toStringValue(episodioMap.get("overview")));
                episodioDTO.setDuracion(toIntegerFromList(episodioMap.get("runtime")));
                lista.add(episodioDTO);
            }
        }
        return lista;
    }

    @SuppressWarnings("unchecked")
    private List<ContenidoDTO> extraerResultados(Map<String, Object> respuesta, String tipoForzado) {
        if (respuesta == null || respuesta.isEmpty()) {
            return Collections.emptyList();
        }

        Object resultsObject = respuesta.get("results");
        if (!(resultsObject instanceof List<?> results)) {
            return Collections.emptyList();
        }

        List<ContenidoDTO> lista = new ArrayList<>();
        for (Object item : results) {
            if (item instanceof Map<?, ?> itemMap) {
                ContenidoDTO dto = mapearBasico((Map<String, Object>) itemMap, tipoForzado);
                if (dto != null) {
                    lista.add(dto);
                }
            }
        }
        return lista;
    }

    private Map<String, Object> callTmdb(String path, Map<String, String> queryParams) {
        try {
            UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(baseUrl + path)
                    .queryParam("api_key", apiKey);

            for (Map.Entry<String, String> entry : queryParams.entrySet()) {
                builder.queryParam(entry.getKey(), entry.getValue());
            }

            HttpHeaders headers = new HttpHeaders();
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    builder.toUriString(),
                    HttpMethod.GET,
                    entity,
                    Map.class
            );

            return response.getBody();
        } catch (RestClientException ex) {
            return Collections.emptyMap();
        }
    }

    private ContenidoDTO mapearBasico(Map<String, Object> item, String tipoForzado) {
        String tipo = tipoForzado != null ? tipoForzado : convertirTipoAInterno(toStringValue(item.get("media_type")));
        if (!"pelicula".equals(tipo) && !"serie".equals(tipo)) {
            return null;
        }

        ContenidoDTO dto = new ContenidoDTO();
        dto.setTmdbId(toLong(item.get("id")));
        dto.setTipo(tipo);
        dto.setTitulo(obtenerTitulo(item, tipo));
        dto.setTituloOriginal(obtenerTituloOriginal(item, tipo));
        dto.setDescripcion(toStringValue(item.get("overview")));
        dto.setFechaEstreno(obtenerFecha(item, tipo));
        dto.setIdiomaOriginal(toStringValue(item.get("original_language")));
        dto.setValoracionMedia(toDouble(item.get("vote_average")));
        dto.setPopularidad(toDouble(item.get("popularity")));
        dto.setPosterPath(construirImagen(toStringValue(item.get("poster_path"))));
        dto.setImagenPrincipal(construirImagen(toStringValue(item.get("backdrop_path"))));
        
        Object genreIdsObject = item.get("genre_ids");
        if (genreIdsObject instanceof List<?> genreIds && !genreIds.isEmpty()) {
            Integer gid = toInteger(genreIds.get(0));
            dto.setGeneroId(gid);
            generoRepository.findById(gid).ifPresent(g -> dto.setNombreGenero(g.getNombre()));
        }
        
        return dto;
    }

    @SuppressWarnings("unchecked")
    private ContenidoDTO mapearDetalle(Map<String, Object> item, String tipo) {
        ContenidoDTO dto = mapearBasico(item, tipo);
        if (dto == null) {
            return null;
        }

        dto.setTituloOriginal(obtenerTituloOriginal(item, tipo));
        dto.setDescripcion(toStringValue(item.get("overview")));
        dto.setNumeroTemporadas(toInteger(item.get("number_of_seasons")));
        dto.setNumeroEpisodios(toInteger(item.get("number_of_episodes")));

        Object genresObject = item.get("genres");
        if (genresObject instanceof List<?> genres && !genres.isEmpty()) {
            Object firstGenre = genres.get(0);
            if (firstGenre instanceof Map<?, ?> genreMap) {
                Integer gid = toInteger(genreMap.get("id"));
                dto.setGeneroId(gid);
                generoRepository.findById(gid).ifPresent(g -> dto.setNombreGenero(g.getNombre()));
            }
        }

        Object seasonsObject = item.get("seasons");
        if (seasonsObject instanceof List<?> seasons) {
            List<TemporadaDTO> temporadas = new ArrayList<>();
            for (Object season : seasons) {
                if (season instanceof Map<?, ?> seasonMap) {
                    TemporadaDTO temporadaDTO = new TemporadaDTO();
                    temporadaDTO.setNumeroTemporada(toInteger(seasonMap.get("season_number")));
                    temporadaDTO.setNombre(toStringValue(seasonMap.get("name")));
                    temporadaDTO.setFechaEstreno(toStringValue(seasonMap.get("air_date")));
                    temporadaDTO.setNumeroEpisodios(toInteger(seasonMap.get("episode_count")));
                    temporadaDTO.setDescripcion(toStringValue(seasonMap.get("overview")));
                    temporadaDTO.setPosterPath(construirImagen(toStringValue(seasonMap.get("poster_path"))));
                    temporadas.add(temporadaDTO);
                }
            }
            dto.setTemporadas(temporadas);
        }
        return dto;
    }

    private String obtenerTitulo(Map<String, Object> item, String tipo) {
        if ("serie".equals(tipo)) {
            return toStringValue(item.get("name"));
        }
        return toStringValue(item.get("title"));
    }

    private String obtenerTituloOriginal(Map<String, Object> item, String tipo) {
        if ("serie".equals(tipo)) {
            return toStringValue(item.get("original_name"));
        }
        return toStringValue(item.get("original_title"));
    }

    private String obtenerFecha(Map<String, Object> item, String tipo) {
        if ("serie".equals(tipo)) {
            return toStringValue(item.get("first_air_date"));
        }
        return toStringValue(item.get("release_date"));
    }

    private String convertirTipoAInterno(String tipoTmdb) {
        if ("movie".equalsIgnoreCase(tipoTmdb)) {
            return "pelicula";
        }
        if ("tv".equalsIgnoreCase(tipoTmdb)) {
            return "serie";
        }
        return "";
    }

    private String convertirTipoATmdb(String tipo) {
        if ("serie".equalsIgnoreCase(tipo) || "tv".equalsIgnoreCase(tipo)) {
            return "tv";
        }
        return "movie";
    }

    private String construirImagen(String path) {
        if (path == null || path.isBlank() || "null".equals(path)) {
            return null;
        }
        return "https://image.tmdb.org/t/p/w500" + path;
    }

    private String toStringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private Long toLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value != null) {
            return Long.parseLong(String.valueOf(value));
        }
        return null;
    }

    private Integer toInteger(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value != null && !String.valueOf(value).isBlank()) {
            return Integer.parseInt(String.valueOf(value));
        }
        return null;
    }

    private Integer toIntegerFromList(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return null;
    }

    private Double toDouble(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        if (value != null && !String.valueOf(value).isBlank()) {
            return Double.parseDouble(String.valueOf(value));
        }
        return null;
    }
}
