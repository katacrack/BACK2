package com.example.back2.service;

import com.example.back2.dto.ContenidoDTO;
import com.example.back2.dto.EstadoContenidoDTO;
import com.example.back2.dto.UserContentDTO;
import com.example.back2.model.Contenido;
import com.example.back2.model.UserContent;
import com.example.back2.model.Usuario;
import com.example.back2.repository.ContenidoRepository;
import com.example.back2.repository.UserContentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;


@Service
public class UserContentService {

    @Autowired
    private UserContentRepository repo;

    @Autowired
    private ContenidoRepository contenidoRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private TmdbService tmdbService;

    @Autowired
    private FabricaContenidoService fabricaContenido;

    @Autowired
    private FabricaUserContentService fabricaUserContent;

    @Autowired
    private EstadisticaMensualService estadisticaMensualService;


    public UserContentDTO actualizarEstado(String username, String tipo, Long tmdbId, EstadoContenidoDTO dto) {
        Usuario usuario = usuarioService.findEntityByUsername(username);
        if (usuario == null) {
            return null;
        }

        ContenidoDTO detalleTmdb = tmdbService.obtenerDetalle(tipo, tmdbId);
        if (detalleTmdb == null) {
            return null;
        }

        Contenido contenido = guardarContenido(detalleTmdb);
        UserContent relacion = repo.findByUsuarioIdAndContenidoId(usuario.getId(), contenido.getId())
                .orElse(new UserContent());

        if (relacion.getId() == null) {
            relacion.setUsuario(usuario);
            relacion.setContenido(contenido);
        }

        if (dto.getFavorito() != null) {
            relacion.setFavorito(dto.getFavorito());
            if (dto.getFavorito()) {
                relacion.setVisto(true);
                if (!StringUtils.hasText(relacion.getFechaVisualizacion())) {
                    relacion.setFechaVisualizacion(LocalDateTime.now().toString());
                }
                if (!StringUtils.hasText(relacion.getFechaVisto())) {
                    relacion.setFechaVisto(LocalDateTime.now().toString());
                }
                if (!StringUtils.hasText(relacion.getFechaFavorito())) {
                    relacion.setFechaFavorito(LocalDateTime.now().toString());
                }
            } else {
                relacion.setFechaFavorito(null);
            }
        }
        if (dto.getPorVer() != null) {
            relacion.setPorVer(dto.getPorVer());
        }
        if (dto.getVisto() != null) {
            relacion.setVisto(dto.getVisto());
            if (dto.getVisto()) {
                relacion.setFechaVisualizacion(LocalDateTime.now().toString());
                if (!StringUtils.hasText(relacion.getFechaVisto())) {
                    relacion.setFechaVisto(LocalDateTime.now().toString());
                }
            } else {
                relacion.setFechaVisualizacion(null);
                relacion.setFechaVisto(null);
            }
        }
        if (dto.getValoracionPersonal() != null) {
            relacion.setValoracionPersonal(dto.getValoracionPersonal());
            relacion.setVisto(true);
            if (!StringUtils.hasText(relacion.getFechaVisualizacion())) {
                relacion.setFechaVisualizacion(LocalDateTime.now().toString());
            }
            if (!StringUtils.hasText(relacion.getFechaVisto())) {
                relacion.setFechaVisto(LocalDateTime.now().toString());
            }
        }
        if (dto.getResena() != null) {
            relacion.setResena(dto.getResena());
            relacion.setVisto(true);
            if (!StringUtils.hasText(relacion.getFechaVisualizacion())) {
                relacion.setFechaVisualizacion(LocalDateTime.now().toString());
            }
            if (!StringUtils.hasText(relacion.getFechaVisto())) {
                relacion.setFechaVisto(LocalDateTime.now().toString());
            }
        }

        if (relacion.isVisto()) {
            relacion.setPorVer(false);
        }

        UserContent guardado = repo.save(relacion);
        // Actualizar estadísticas tras cada cambio
        estadisticaMensualService.actualizarEstadisticasMensuales(usuario);
        return fabricaUserContent.createUserContentDTO(guardado);
    }


    public List<UserContentDTO> getFavoritos(String username) {
        Usuario usuario = usuarioService.findEntityByUsername(username);
        return fabricaUserContent.crearUserContentDTO(repo.findByUsuarioIdAndFavoritoTrue(usuario.getId()));
    }

    public List<UserContentDTO> getPorVer(String username) {
        Usuario usuario = usuarioService.findEntityByUsername(username);
        return fabricaUserContent.crearUserContentDTO(repo.findByUsuarioIdAndPorVerTrue(usuario.getId()));
    }

    public List<UserContentDTO> getVistos(String username) {
        Usuario usuario = usuarioService.findEntityByUsername(username);
        return fabricaUserContent.crearUserContentDTO(repo.findByUsuarioIdAndVistoTrue(usuario.getId()));
    }


    public List<UserContentDTO> getPorGenero(String username, Integer generoId) {
        Usuario usuario = usuarioService.findEntityByUsername(username);
        return fabricaUserContent.crearUserContentDTO(repo.findByUsuarioIdAndContenidoGeneroId(usuario.getId(), generoId));
    }


    public void aplicarEstadoUsuario(ContenidoDTO dto, String username) {
        if (dto == null || !StringUtils.hasText(username)) {
            return;
        }

        Usuario usuario = usuarioService.findEntityByUsername(username);
        if (usuario == null || dto.getTmdbId() == null || !StringUtils.hasText(dto.getTipo())) {
            return;
        }

        UserContent relacion = repo.findByUsuarioIdAndContenidoTmdbIdAndContenidoTipo(
                usuario.getId(),
                dto.getTmdbId(),
                dto.getTipo()
        ).orElse(null);

        if (relacion == null) {
            return;
        }

        dto.setFavorito(relacion.isFavorito());
        dto.setPorVer(relacion.isPorVer());
        dto.setVisto(relacion.isVisto());
        dto.setValoracionPersonal(relacion.getValoracionPersonal());
        dto.setFechaVisualizacion(relacion.getFechaVisualizacion());
        dto.setResena(relacion.getResena());
    }


    private Contenido guardarContenido(ContenidoDTO dto) {
        Contenido contenido = contenidoRepository.findByTmdbIdAndTipo(dto.getTmdbId(), dto.getTipo())
                .orElse(fabricaContenido.createContenido(dto));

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

        return contenidoRepository.save(contenido);
    }
}
