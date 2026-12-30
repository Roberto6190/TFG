package com.montesibericos.backend.controlador;

import com.montesibericos.backend.seguridad.UsuarioActual;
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

    @Autowired
    private UsuarioActual usuarioActual;

    // Listar TODAS las jornadas: solo ADMIN
    @GetMapping
    public List<Jornada> obtenerTodos() {
        usuarioActual.exigirAdmin();
        return jornadaServicio.obtenerTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Jornada> obtenerPorId(@PathVariable Long id) {
        Jornada jornada = jornadaServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(jornada.getUsuario().getIdUsuario());
        return ResponseEntity.ok(jornada);
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<Jornada> obtenerPorUsuario(@PathVariable Long idUsuario) {
        usuarioActual.exigirPropietarioOAdmin(idUsuario);
        return jornadaServicio.obtenerPorUsuario(idUsuario);
    }

    @GetMapping("/usuario/{idUsuario}/pendientes")
    public List<Jornada> obtenerPendientesSincronizar(@PathVariable Long idUsuario) {
        usuarioActual.exigirPropietarioOAdmin(idUsuario);
        return jornadaServicio.obtenerPendientesSincronizar(idUsuario);
    }

    @PostMapping
    public ResponseEntity<Jornada> crear(@RequestBody Jornada jornada) {
        jornada.setIdJornada(null);                     // siempre crea una nueva, nunca pisa otra
        jornada.setUsuario(usuarioActual.obtener());    // el dueño es quien tiene la sesión
        return ResponseEntity.ok(jornadaServicio.crear(jornada));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Jornada> actualizar(@PathVariable Long id,
                                              @RequestBody Jornada jornada) {
        Jornada existente = jornadaServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(existente.getUsuario().getIdUsuario());
        return ResponseEntity.ok(jornadaServicio.actualizar(id, jornada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Jornada existente = jornadaServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(existente.getUsuario().getIdUsuario());
        jornadaServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
