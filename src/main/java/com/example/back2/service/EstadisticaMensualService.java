package com.example.back2.service;

import com.example.back2.dto.EstadisticaMensualDTO;
import com.example.back2.model.EstadisticaMensual;
import com.example.back2.model.UserContent;
import com.example.back2.model.Usuario;
import com.example.back2.repository.EstadisticaMensualRepository;
import com.example.back2.repository.GeneroRepository;
import com.example.back2.repository.UserContentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Service
public class EstadisticaMensualService {

    @Autowired
    private EstadisticaMensualRepository estadisticaMensualRepository;

    @Autowired
    private UserContentRepository userContentRepository;

    @Autowired
    private GeneroRepository generoRepository;

    @Autowired
    private FabricaEstadisticaMensualService fabrica;

    public void actualizarEstadisticasMensuales(Usuario usuario) {
        LocalDate hoy = LocalDate.now();
        int mes = hoy.getMonthValue();
        int año = hoy.getYear();

        EstadisticaMensual stats = estadisticaMensualRepository.findByUsuarioIdAndMesAndAño(usuario.getId(), mes, año)
                .orElse(new EstadisticaMensual());

        if (stats.getId() == null) {
            stats.setUsuario(usuario);
            stats.setMes(mes);
            stats.setAño(año);
        }

        List<UserContent> todosLosContenidos = userContentRepository.findByUsuarioId(usuario.getId());

        List<UserContent> vistos = todosLosContenidos.stream().filter(UserContent::isVisto).collect(Collectors.toList());
        List<UserContent> favoritos = todosLosContenidos.stream().filter(UserContent::isFavorito).collect(Collectors.toList());

        stats.setTitulosVistos(vistos.size());
        stats.setNumeroTitulosFavoritos(favoritos.size());

        if (!vistos.isEmpty()) {
            vistos.stream()
                    .filter(c -> c.getValoracionPersonal() != null)
                    .max(Comparator.comparing(UserContent::getValoracionPersonal))
                    .ifPresent(c -> {
                        stats.setTituloMejorValorado(c.getContenido().getTitulo());
                        stats.setMejorValoradoTmdbId(c.getContenido().getTmdbId());
                        stats.setMejorValoradoTipo(c.getContenido().getTipo());
                    });

            vistos.stream()
                    .filter(c -> c.getValoracionPersonal() != null)
                    .min(Comparator.comparing(UserContent::getValoracionPersonal))
                    .ifPresent(c -> {
                        stats.setTituloPeorValorado(c.getContenido().getTitulo());
                        stats.setPeorValoradoTmdbId(c.getContenido().getTmdbId());
                        stats.setPeorValoradoTipo(c.getContenido().getTipo());
                    });

            double media = vistos.stream()
                    .filter(c -> c.getValoracionPersonal() != null)
                    .mapToDouble(UserContent::getValoracionPersonal)
                    .average()
                    .orElse(0.0);
            stats.setValoracionMedia(media);

            vistos.stream()
                    .filter(c -> StringUtils.hasText(c.getFechaVisto()))
                    .max(Comparator.comparing(UserContent::getFechaVisto))
                    .ifPresent(c -> {
                        stats.setUltimoVisto(c.getContenido().getTitulo());
                        stats.setUltimoVistoTmdbId(c.getContenido().getTmdbId());
                        stats.setUltimoVistoTipo(c.getContenido().getTipo());
                    });
        }

        if (!favoritos.isEmpty()) {
            favoritos.stream()
                    .filter(c -> StringUtils.hasText(c.getFechaFavorito()))
                    .max(Comparator.comparing(UserContent::getFechaFavorito))
                    .ifPresent(c -> {
                        stats.setUltimoFavorito(c.getContenido().getTitulo());
                        stats.setUltimoFavoritoTmdbId(c.getContenido().getTmdbId());
                        stats.setUltimoFavoritoTipo(c.getContenido().getTipo());
                    });
        }

        Map<Integer, List<UserContent>> porGenero = vistos.stream()
                .filter(c -> c.getContenido().getGeneroId() != null)
                .collect(Collectors.groupingBy(c -> c.getContenido().getGeneroId()));

        if (!porGenero.isEmpty()) {
            long maxVistos = porGenero.values().stream()
                    .mapToLong(List::size)
                    .max()
                    .orElse(0);

            List<Integer> idsConMaxVistos = porGenero.entrySet().stream()
                    .filter(e -> e.getValue().size() == maxVistos)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());

            if (idsConMaxVistos.size() > 1) {
                stats.setGeneroMasVisto("Ningún género más visto");
                stats.setGeneroMasVistoId(null);
            } else if (!idsConMaxVistos.isEmpty()) {
                Integer idMasVisto = idsConMaxVistos.get(0);
                stats.setGeneroMasVistoId(idMasVisto);
                generoRepository.findById(idMasVisto).ifPresent(g -> stats.setGeneroMasVisto(g.getNombre()));
            }

            Map<Integer, Double> valoracionMediaPorGenero = porGenero.entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            e -> e.getValue().stream()
                                    .filter(c -> c.getValoracionPersonal() != null)
                                    .mapToDouble(UserContent::getValoracionPersonal)
                                    .average()
                                    .orElse(-1.0)
                    ));

            double maxMedia = valoracionMediaPorGenero.values().stream()
                    .mapToDouble(Double::doubleValue)
                    .max()
                    .orElse(-1.0);

            if (maxMedia >= 0) {
                List<Integer> idsConMaxMedia = valoracionMediaPorGenero.entrySet().stream()
                        .filter(e -> e.getValue() == maxMedia)
                        .map(Map.Entry::getKey)
                        .collect(Collectors.toList());

                Integer idMejorValorado = null;
                if (idsConMaxMedia.size() == 1) {
                    idMejorValorado = idsConMaxMedia.get(0);
                } else {
                    double maxNotaAbsoluta = -1.0;
                    for (Integer idGen : idsConMaxMedia) {
                        double maxNotaGen = porGenero.get(idGen).stream()
                                .filter(c -> c.getValoracionPersonal() != null)
                                .mapToDouble(UserContent::getValoracionPersonal)
                                .max()
                                .orElse(-1.0);
                        if (maxNotaGen > maxNotaAbsoluta) {
                            maxNotaAbsoluta = maxNotaGen;
                            idMejorValorado = idGen;
                        }
                    }
                }

                if (idMejorValorado != null) {
                    stats.setGeneroMejorValoradoId(idMejorValorado);
                    Integer finalIdMejorValorado = idMejorValorado;
                    generoRepository.findById(idMejorValorado).ifPresent(g -> stats.setGeneroMejorValorado(g.getNombre()));
                }
            }

            double minMedia = valoracionMediaPorGenero.values().stream()
                    .filter(v -> v >= 0)
                    .mapToDouble(Double::doubleValue)
                    .min()
                    .orElse(-1.0);

            if (minMedia >= 0) {
                List<Integer> idsConMinMedia = valoracionMediaPorGenero.entrySet().stream()
                        .filter(e -> e.getValue() == minMedia)
                        .map(Map.Entry::getKey)
                        .collect(Collectors.toList());

                Integer idPeorValorado = null;
                if (idsConMinMedia.size() == 1) {
                    idPeorValorado = idsConMinMedia.get(0);
                } else {
                    double minNotaAbsoluta = 11.0;
                    for (Integer idGen : idsConMinMedia) {
                        double minNotaGen = porGenero.get(idGen).stream()
                                .filter(c -> c.getValoracionPersonal() != null)
                                .mapToDouble(UserContent::getValoracionPersonal)
                                .min()
                                .orElse(11.0);
                        if (minNotaGen < minNotaAbsoluta) {
                            minNotaAbsoluta = minNotaGen;
                            idPeorValorado = idGen;
                        }
                    }
                }

                if (idPeorValorado != null) {
                    stats.setGeneroPeorValoradoId(idPeorValorado);
                    generoRepository.findById(idPeorValorado).ifPresent(g -> stats.setGeneroPeorValorado(g.getNombre()));
                }
            }
        }

        estadisticaMensualRepository.save(stats);
    }

    public List<EstadisticaMensualDTO> getEstadisticasMensuales(Usuario usuario) {
        List<EstadisticaMensual> lista = estadisticaMensualRepository.findByUsuarioIdOrderByAñoDescMesDesc(usuario.getId());
        return fabrica.crearEstadisticasMensualesDTO(lista);
    }
}
