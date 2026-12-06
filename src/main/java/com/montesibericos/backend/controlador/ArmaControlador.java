package com.montesibericos.backend.controlador;

import com.montesibericos.backend.tablas.Arma;
import com.montesibericos.backend.servicio.ArmaServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/armas")
public class ArmaControlador {

    @Autowired
    private ArmaServicio armaServicio;

    @GetMapping
    public List<Arma> obtenerTodos() {
        return armaServicio.obtenerTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Arma> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(armaServicio.obtenerPorId(id));
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<Arma> obtenerPorUsuario(@PathVariable Long idUsuario) {
        return armaServicio.obtenerPorUsuario(idUsuario);
    }

    @PostMapping
    public ResponseEntity<Arma> crear(@RequestBody Arma arma) {
        return ResponseEntity.ok(armaServicio.crear(arma));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Arma> actualizar(@PathVariable Long id,
                                           @RequestBody Arma arma) {
        return ResponseEntity.ok(armaServicio.actualizar(id, arma));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        armaServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}