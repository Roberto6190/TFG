package com.montesibericos.backend.controlador;

import com.montesibericos.backend.tablas.Publicacion;
import com.montesibericos.backend.servicio.PublicacionServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/publicaciones")
public class PublicacionControlador {

    @Autowired
    private PublicacionServicio publicacionServicio;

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
        return ResponseEntity.ok(publicacionServicio.crear(publicacion));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Publicacion> actualizar(@PathVariable Long id,
                                                  @RequestBody Publicacion publicacion) {
        return ResponseEntity.ok(publicacionServicio.actualizar(id, publicacion));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        publicacionServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}