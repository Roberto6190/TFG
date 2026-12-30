package com.montesibericos.backend.controlador;

import com.montesibericos.backend.seguridad.UsuarioActual;
import com.montesibericos.backend.tablas.Jornada;
import com.montesibericos.backend.tablas.PiezaCobrada;
import com.montesibericos.backend.servicio.JornadaServicio;
import com.montesibericos.backend.servicio.PiezaCobradaServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/piezas")
public class PiezaCobradaControlador {

    @Autowired
    private PiezaCobradaServicio piezaCobradaServicio;

    @Autowired
    private JornadaServicio jornadaServicio;

    @Autowired
    private UsuarioActual usuarioActual;

    // Listar TODAS las piezas: solo ADMIN
    @GetMapping
    public List<PiezaCobrada> obtenerTodos() {
        usuarioActual.exigirAdmin();
        return piezaCobradaServicio.obtenerTodos();
    }

    // El dueño de una pieza es el dueño de su jornada
    @GetMapping("/{id}")
    public ResponseEntity<PiezaCobrada> obtenerPorId(@PathVariable Long id) {
        PiezaCobrada pieza = piezaCobradaServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(pieza.getJornada().getUsuario().getIdUsuario());
        return ResponseEntity.ok(pieza);
    }

    @GetMapping("/jornada/{idJornada}")
    public List<PiezaCobrada> obtenerPorJornada(@PathVariable Long idJornada) {
        Jornada jornada = jornadaServicio.obtenerPorId(idJornada);
        usuarioActual.exigirPropietarioOAdmin(jornada.getUsuario().getIdUsuario());
        return piezaCobradaServicio.obtenerPorJornada(idJornada);
    }

    @PostMapping
    public ResponseEntity<PiezaCobrada> crear(@RequestBody PiezaCobrada pieza) {
        if (pieza.getJornada() == null || pieza.getJornada().getIdJornada() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Falta la jornada (jornada.idJornada)");
        }
        Jornada jornada = jornadaServicio.obtenerPorId(pieza.getJornada().getIdJornada());
        usuarioActual.exigirPropietarioOAdmin(jornada.getUsuario().getIdUsuario());
        pieza.setIdPieza(null);        // siempre crea una nueva, nunca pisa otra
        pieza.setJornada(jornada);
        return ResponseEntity.ok(piezaCobradaServicio.crear(pieza));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PiezaCobrada> actualizar(@PathVariable Long id,
                                                   @RequestBody PiezaCobrada pieza) {
        PiezaCobrada existente = piezaCobradaServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(existente.getJornada().getUsuario().getIdUsuario());
        return ResponseEntity.ok(piezaCobradaServicio.actualizar(id, pieza));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        PiezaCobrada existente = piezaCobradaServicio.obtenerPorId(id);
        usuarioActual.exigirPropietarioOAdmin(existente.getJornada().getUsuario().getIdUsuario());
        piezaCobradaServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
