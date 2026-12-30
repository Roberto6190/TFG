package com.montesibericos.backend.controlador;

import com.montesibericos.backend.dto.ClimaRespuesta;
import com.montesibericos.backend.servicio.ClimaServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clima")
public class ClimaControlador {

    @Autowired
    private ClimaServicio climaServicio;

    // GET /api/clima?lat=40.15&lon=-5.25  (cualquier usuario con sesión)
    @GetMapping
    public ResponseEntity<ClimaRespuesta> obtenerClima(@RequestParam("lat") double lat,
                                                       @RequestParam("lon") double lon) {
        return ResponseEntity.ok(climaServicio.obtenerClima(lat, lon));
    }
}
