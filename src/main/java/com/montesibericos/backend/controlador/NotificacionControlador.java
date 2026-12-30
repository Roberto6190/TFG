package com.montesibericos.backend.controlador;

import com.montesibericos.backend.seguridad.UsuarioActual;
import com.montesibericos.backend.tablas.Notificacion;
import com.montesibericos.backend.servicio.NotificacionServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionControlador {

    @Autowired
    private NotificacionServicio notificacionServicio;

    @Autowired
    private UsuarioActual usuarioActual;

    @GetMapping("/usuario/{idUsuario}")
    public List<Notificacion> obtenerPorUsuario(@PathVariable Long idUsuario) {
        usuarioActual.exigirPropietarioOAdmin(idUsuario);
        return notificacionServicio.obtenerPorUsuario(idUsuario);
    }

    // Solo las que todavía no ha leído (para el globo con el número en la app)
    @GetMapping("/usuario/{idUsuario}/no-leidas")
    public List<Notificacion> obtenerNoLeidas(@PathVariable Long idUsuario) {
        usuarioActual.exigirPropietarioOAdmin(idUsuario);
        return notificacionServicio.obtenerNoLeidasPorUsuario(idUsuario);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Notificacion> obtenerPorId(@PathVariable Long id) {
        Notificacion notificacion = notificacionServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(notificacion.getUsuario().getIdUsuario());
        return ResponseEntity.ok(notificacion);
    }

    // Las notificaciones las crea el sistema (ADMIN), no los cazadores
    @PostMapping
    public ResponseEntity<Notificacion> crear(@RequestBody Notificacion notificacion) {
        usuarioActual.exigirAdmin();
        notificacion.setIdNotificacion(null);
        return ResponseEntity.ok(notificacionServicio.crear(notificacion));
    }

    @PutMapping("/{id}/leida")
    public ResponseEntity<Notificacion> marcarLeida(@PathVariable Long id) {
        Notificacion existente = notificacionServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(existente.getUsuario().getIdUsuario());
        return ResponseEntity.ok(notificacionServicio.marcarComoLeida(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Notificacion existente = notificacionServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(existente.getUsuario().getIdUsuario());
        notificacionServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}