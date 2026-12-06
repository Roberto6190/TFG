package com.montesibericos.backend.controlador;

import com.montesibericos.backend.tablas.Jornada;
import com.montesibericos.backend.servicio.JornadaServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jornadas")
public class JornadaControlador {

    @Autowired
    private JornadaServicio jornadaServicio;

    @GetMapping
    public List<Jornada> obtenerTodos() {
        return jornadaServicio.obtenerTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Jornada> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(jornadaServicio.obtenerPorId(id));
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<Jornada> obtenerPorUsuario(@PathVariable Long idUsuario) {
        return jornadaServicio.obtenerPorUsuario(idUsuario);
    }

    @GetMapping("/usuario/{idUsuario}/pendientes")
    public List<Jornada> obtenerPendientesSincronizar(@PathVariable Long idUsuario) {
        return jornadaServicio.obtenerPendientesSincronizar(idUsuario);
    }

    @PostMapping
    public ResponseEntity<Jornada> crear(@RequestBody Jornada jornada) {
        return ResponseEntity.ok(jornadaServicio.crear(jornada));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Jornada> actualizar(@PathVariable Long id,
                                              @RequestBody Jornada jornada) {
        return ResponseEntity.ok(jornadaServicio.actualizar(id, jornada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        jornadaServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}