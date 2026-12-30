package com.montesibericos.backend.controlador;

import com.montesibericos.backend.seguridad.UsuarioActual;
import com.montesibericos.backend.servicio.PublicacionServicio;
import com.montesibericos.backend.tablas.Publicacion;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/publicaciones")
public class PublicacionControlador {

    @Autowired
    private PublicacionServicio publicacionServicio;

    @Autowired
    private UsuarioActual usuarioActual;

    // Ver publicaciones: cualquier usuario con sesión (es la parte social)
    @GetMapping
    public List<Publicacion> obtenerTodos() {
        return publicacionServicio.obtenerTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Publicacion> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(publicacionServicio.obtenerPorId(id));
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<Publicacion> obtenerPorUsuario(@PathVariable Long idUsuario) {
        return publicacionServicio.obtenerPorUsuario(idUsuario);
    }

    @PostMapping
    public ResponseEntity<Publicacion> crear(@RequestBody Publicacion publicacion) {
        publicacion.setIdPublicacion(null);                      // siempre crea una nueva
        publicacion.setUsuario(usuarioActual.obtener());         // el autor es quien tiene la sesión
        publicacion.setFechaPublicacion(LocalDateTime.now());    // la fecha la pone el servidor
        publicacion.setLikes(0);                                 // nadie se da likes a mano
        return ResponseEntity.ok(publicacionServicio.crear(publicacion));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Publicacion> actualizar(@PathVariable Long id,
                                                  @RequestBody Publicacion publicacion) {
        Publicacion existente = publicacionServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(existente.getUsuario().getIdUsuario());
        return ResponseEntity.ok(publicacionServicio.actualizar(id, publicacion));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Publicacion existente = publicacionServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(existente.getUsuario().getIdUsuario());
        publicacionServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
