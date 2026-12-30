package com.montesibericos.backend.controlador;

import com.montesibericos.backend.seguridad.UsuarioActual;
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

    @Autowired
    private UsuarioActual usuarioActual;

    // Listar TODAS las reservas: solo ADMIN
    @GetMapping
    public List<Reserva> obtenerTodos() {
        usuarioActual.exigirAdmin();
        return reservaServicio.obtenerTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reserva> obtenerPorId(@PathVariable Long id) {
        Reserva reserva = reservaServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(reserva.getUsuario().getIdUsuario());
        return ResponseEntity.ok(reserva);
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<Reserva> obtenerPorUsuario(@PathVariable Long idUsuario) {
        usuarioActual.exigirPropietarioOAdmin(idUsuario);
        return reservaServicio.obtenerPorUsuario(idUsuario);
    }

    @PostMapping
    public ResponseEntity<Reserva> crear(@RequestBody Reserva reserva) {
        reserva.setIdReserva(null);                     // siempre crea una nueva, nunca pisa otra
        reserva.setUsuario(usuarioActual.obtener());    // el dueño es quien tiene la sesión
        // Un cazador no puede confirmarse su propia reserva: nace siempre Pendiente
        if (!usuarioActual.esAdmin()) {
            reserva.setEstado("Pendiente");
        }
        return ResponseEntity.ok(reservaServicio.crear(reserva));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Reserva> actualizar(@PathVariable Long id,
                                              @RequestBody Reserva reserva) {
        Reserva existente = reservaServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(existente.getUsuario().getIdUsuario());
        // Un cazador puede cambiar fecha o notas, pero no el estado
        if (!usuarioActual.esAdmin()) {
            reserva.setEstado(existente.getEstado());
        }
        return ResponseEntity.ok(reservaServicio.actualizar(id, reserva));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Reserva existente = reservaServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(existente.getUsuario().getIdUsuario());
        reservaServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
