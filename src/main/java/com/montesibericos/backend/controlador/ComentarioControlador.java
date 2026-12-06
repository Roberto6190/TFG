package com.montesibericos.backend.controlador;

import com.montesibericos.backend.tablas.Comentario;
import com.montesibericos.backend.servicio.ComentarioServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comentarios")
public class ComentarioControlador {

    @Autowired
    private ComentarioServicio comentarioServicio;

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
        return ResponseEntity.ok(comentarioServicio.crear(comentario));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        comentarioServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}