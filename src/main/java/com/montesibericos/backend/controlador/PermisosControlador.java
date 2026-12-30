package com.montesibericos.backend.controlador;

import com.montesibericos.backend.seguridad.UsuarioActual;
import com.montesibericos.backend.tablas.Permisos;
import com.montesibericos.backend.servicio.PermisosServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permisos")
public class PermisosControlador {

    @Autowired
    private PermisosServicio permisosServicio;

    @Autowired
    private UsuarioActual usuarioActual;

    @GetMapping("/usuario/{idUsuario}")
    public List<Permisos> obtenerPorUsuario(@PathVariable Long idUsuario) {
        usuarioActual.exigirPropietarioOAdmin(idUsuario);
        return permisosServicio.obtenerPorUsuario(idUsuario);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Permisos> obtenerPorId(@PathVariable Long id) {
        Permisos permiso = permisosServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(permiso.getUsuario().getIdUsuario());
        return ResponseEntity.ok(permiso);
    }

    @PostMapping
    public ResponseEntity<Permisos> crear(@RequestBody Permisos permiso) {
        permiso.setIdPermiso(null);                     // siempre crea uno nuevo, nunca pisa otro
        permiso.setUsuario(usuarioActual.obtener());    // el dueño es quien tiene la sesión
        return ResponseEntity.ok(permisosServicio.crear(permiso));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Permisos> actualizar(@PathVariable Long id,
                                               @RequestBody Permisos permiso) {
        Permisos existente = permisosServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(existente.getUsuario().getIdUsuario());
        return ResponseEntity.ok(permisosServicio.actualizar(id, permiso));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Permisos existente = permisosServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(existente.getUsuario().getIdUsuario());
        permisosServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
