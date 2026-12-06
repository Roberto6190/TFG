package com.montesibericos.backend.controlador;

import com.montesibericos.backend.tablas.PiezaCobrada;
import com.montesibericos.backend.servicio.PiezaCobradaServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/piezas")
public class PiezaCobradaControlador {

    @Autowired
    private PiezaCobradaServicio piezaCobradaServicio;

    @GetMapping
    public List<PiezaCobrada> obtenerTodos() {
        return piezaCobradaServicio.obtenerTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PiezaCobrada> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(piezaCobradaServicio.obtenerPorId(id));
    }

    @GetMapping("/jornada/{idJornada}")
    public List<PiezaCobrada> obtenerPorJornada(@PathVariable Long idJornada) {
        return piezaCobradaServicio.obtenerPorJornada(idJornada);
    }

    @PostMapping
    public ResponseEntity<PiezaCobrada> crear(@RequestBody PiezaCobrada pieza) {
        return ResponseEntity.ok(piezaCobradaServicio.crear(pieza));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PiezaCobrada> actualizar(@PathVariable Long id,
                                                   @RequestBody PiezaCobrada pieza) {
        return ResponseEntity.ok(piezaCobradaServicio.actualizar(id, pieza));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        piezaCobradaServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}