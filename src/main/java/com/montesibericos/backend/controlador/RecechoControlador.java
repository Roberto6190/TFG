package com.montesibericos.backend.controlador;

import com.montesibericos.backend.tablas.Rececho;
import com.montesibericos.backend.servicio.RecechoServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recechos")
public class RecechoControlador {

    @Autowired
    private RecechoServicio recechoServicio;

    @GetMapping
    public List<Rececho> obtenerTodos() {
        return recechoServicio.obtenerTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Rececho> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(recechoServicio.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<Rececho> crear(@RequestBody Rececho rececho) {
        return ResponseEntity.ok(recechoServicio.crear(rececho));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Rececho> actualizar(@PathVariable Long id,
                                              @RequestBody Rececho rececho) {
        return ResponseEntity.ok(recechoServicio.actualizar(id, rececho));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        recechoServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}