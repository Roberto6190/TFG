package com.montesibericos.backend.controlador;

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

    @GetMapping("/usuario/{idUsuario}")
    public List<Permisos> obtenerPorUsuario(@PathVariable Long idUsuario) {
        return permisosServicio.obtenerPorUsuario(idUsuario);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Permisos> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(permisosServicio.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<Permisos> crear(@RequestBody Permisos permiso) {
        return ResponseEntity.ok(permisosServicio.crear(permiso));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Permisos> actualizar(@PathVariable Long id,
                                               @RequestBody Permisos permiso) {
        return ResponseEntity.ok(permisosServicio.actualizar(id, permiso));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        permisosServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}