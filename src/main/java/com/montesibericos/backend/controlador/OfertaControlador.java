package com.montesibericos.backend.controlador;

import com.montesibericos.backend.tablas.Oferta;
import com.montesibericos.backend.servicio.OfertaServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ofertas")
public class OfertaControlador {

    @Autowired
    private OfertaServicio ofertaServicio;

    @GetMapping
    public List<Oferta> obtenerTodos() {
        return ofertaServicio.obtenerTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Oferta> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(ofertaServicio.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<Oferta> crear(@RequestBody Oferta oferta) {
        return ResponseEntity.ok(ofertaServicio.crear(oferta));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Oferta> actualizar(@PathVariable Long id,
                                             @RequestBody Oferta oferta) {
        return ResponseEntity.ok(ofertaServicio.actualizar(id, oferta));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        ofertaServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}