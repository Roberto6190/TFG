package com.montesibericos.backend.controlador;

import com.montesibericos.backend.seguridad.UsuarioActual;
import com.montesibericos.backend.servicio.ComentarioServicio;
import com.montesibericos.backend.tablas.Comentario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/comentarios")
public class ComentarioControlador {

    @Autowired
    private ComentarioServicio comentarioServicio;

    @Autowired
    private UsuarioActual usuarioActual;

    // Ver comentarios: cualquier usuario con sesión
    @GetMapping("/publicacion/{idPublicacion}")
    public List<Comentario> obtenerPorPublicacion(@PathVariable Long idPublicacion) {
        return comentarioServicio.obtenerPorPublicacion(idPublicacion);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Comentario> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(comentarioServicio.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<Comentario> crear(@RequestBody Comentario comentario) {
        if (comentario.getPublicacion() == null
                || comentario.getPublicacion().getIdPublicacion() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Falta la publicacion (publicacion.idPublicacion)");
        }
        comentario.setIdComentario(null);                        // siempre crea uno nuevo
        comentario.setUsuario(usuarioActual.obtener());          // el autor es quien tiene la sesión
        comentario.setFechaComentario(LocalDateTime.now());      // la fecha la pone el servidor
        return ResponseEntity.ok(comentarioServicio.crear(comentario));
    }

    // Solo borra el autor del comentario (o un ADMIN)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Comentario existente = comentarioServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(existente.getUsuario().getIdUsuario());
        comentarioServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
