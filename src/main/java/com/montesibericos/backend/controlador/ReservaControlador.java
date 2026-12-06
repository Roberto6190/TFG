package com.montesibericos.backend.controlador;

import com.montesibericos.backend.tablas.Reserva;
import com.montesibericos.backend.servicio.ReservaServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaControlador {

    @Autowired
    private ReservaServicio reservaServicio;

    @GetMapping
    public List<Reserva> obtenerTodos() {
        return reservaServicio.obtenerTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reserva> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(reservaServicio.obtenerPorId(id));
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<Reserva> obtenerPorUsuario(@PathVariable Long idUsuario) {
        return reservaServicio.obtenerPorUsuario(idUsuario);
    }

    @PostMapping
    public ResponseEntity<Reserva> crear(@RequestBody Reserva reserva) {
        return ResponseEntity.ok(reservaServicio.crear(reserva));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Reserva> actualizar(@PathVariable Long id,
                                              @RequestBody Reserva reserva) {
        return ResponseEntity.ok(reservaServicio.actualizar(id, reserva));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        reservaServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}