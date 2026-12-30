package com.montesibericos.backend.controlador;

import com.montesibericos.backend.dto.LunaRespuesta;
import com.montesibericos.backend.servicio.LunaServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/luna")
public class LunaControlador {

    @Autowired
    private LunaServicio lunaServicio;

    // GET /api/luna?fecha=2027-01-15  (si no se manda fecha, usa hoy)
    @GetMapping
    public ResponseEntity<LunaRespuesta> obtenerFase(
            @RequestParam(value = "fecha", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        LocalDate dia = (fecha != null) ? fecha : LocalDate.now();
        return ResponseEntity.ok(lunaServicio.obtenerFase(dia));
    }
}
