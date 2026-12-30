package com.montesibericos.backend.controlador;

import com.montesibericos.backend.seguridad.UsuarioActual;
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

    @Autowired
    private UsuarioActual usuarioActual;

    // Listar TODAS las armas: solo ADMIN
    @GetMapping
    public List<Arma> obtenerTodos() {
        usuarioActual.exigirAdmin();
        return armaServicio.obtenerTodos();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Arma> obtenerPorId(@PathVariable Long id) {
        Arma arma = armaServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(arma.getUsuario().getIdUsuario());
        return ResponseEntity.ok(arma);
    }

    @GetMapping("/usuario/{idUsuario}")
    public List<Arma> obtenerPorUsuario(@PathVariable Long idUsuario) {
        usuarioActual.exigirPropietarioOAdmin(idUsuario);
        return armaServicio.obtenerPorUsuario(idUsuario);
    }

    @PostMapping
    public ResponseEntity<Arma> crear(@RequestBody Arma arma) {
        arma.setIdArmas(null);                       // siempre crea una nueva, nunca pisa otra
        arma.setUsuario(usuarioActual.obtener());    // el dueño es quien tiene la sesión
        return ResponseEntity.ok(armaServicio.crear(arma));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Arma> actualizar(@PathVariable Long id,
                                           @RequestBody Arma arma) {
        Arma existente = armaServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(existente.getUsuario().getIdUsuario());
        return ResponseEntity.ok(armaServicio.actualizar(id, arma));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        Arma existente = armaServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(existente.getUsuario().getIdUsuario());
        armaServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
