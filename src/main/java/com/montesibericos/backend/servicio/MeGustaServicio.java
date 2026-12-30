package com.montesibericos.backend.servicio;

import com.montesibericos.backend.dto.LikeRespuesta;
import com.montesibericos.backend.repositorio.MeGustaRepositorio;
import com.montesibericos.backend.repositorio.PublicacionRepositorio;
import com.montesibericos.backend.tablas.MeGusta;
import com.montesibericos.backend.tablas.Publicacion;
import com.montesibericos.backend.tablas.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MeGustaServicio {

    @Autowired
    private MeGustaRepositorio meGustaRepositorio;

    @Autowired
    private PublicacionServicio publicacionServicio;

    @Autowired
    private PublicacionRepositorio publicacionRepositorio;

    // Dar me gusta. @Transactional = o se hace todo (guardar el me gusta y actualizar el contador) o nada
    @Transactional
    public LikeRespuesta darMeGusta(Long idPublicacion, Usuario usuario) {
        Publicacion publicacion = publicacionServicio.obtenerPorId(idPublicacion);

        if (meGustaRepositorio.existsByPublicacion_IdPublicacionAndUsuario_IdUsuario(
                idPublicacion, usuario.getIdUsuario())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya has dado me gusta a esta publicación");
        }

        MeGusta meGusta = new MeGusta();
        meGusta.setPublicacion(publicacion);
        meGusta.setUsuario(usuario);
        meGusta.setFechaMeGusta(LocalDateTime.now());
        meGustaRepositorio.saveAndFlush(meGusta);

        return actualizarContador(publicacion, true);
    }

    // Quitar me gusta
    @Transactional
    public LikeRespuesta quitarMeGusta(Long idPublicacion, Usuario usuario) {
        Publicacion publicacion = publicacionServicio.obtenerPorId(idPublicacion);

        MeGusta meGusta = meGustaRepositorio
                .findByPublicacion_IdPublicacionAndUsuario_IdUsuario(idPublicacion, usuario.getIdUsuario())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No habías dado me gusta a esta publicación"));

        meGustaRepositorio.delete(meGusta);
        meGustaRepositorio.flush();

        return actualizarContador(publicacion, false);
    }

    // Ids de las publicaciones que le gustan a un usuario (para pintar el corazon relleno en el feed)
    public List<Long> idsPublicacionesQueLeGustan(Long idUsuario) {
        return meGustaRepositorio.findByUsuario_IdUsuario(idUsuario).stream()
                .map(m -> m.getPublicacion().getIdPublicacion())
                .toList();
    }

    // El contador PUBLICACION.LIKES siempre se recalcula contando filas: nunca se suma ni se resta a mano
    private LikeRespuesta actualizarContador(Publicacion publicacion, boolean meGusta) {
        int total = (int) meGustaRepositorio.countByPublicacion_IdPublicacion(publicacion.getIdPublicacion());
        publicacion.setLikes(total);
        publicacionRepositorio.save(publicacion);
        return new LikeRespuesta(publicacion.getIdPublicacion(), total, meGusta);
    }
}
