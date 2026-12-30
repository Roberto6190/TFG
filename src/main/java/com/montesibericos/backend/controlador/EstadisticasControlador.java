package com.montesibericos.backend.controlador;

import com.montesibericos.backend.dto.EstadisticasRespuesta;
import com.montesibericos.backend.seguridad.UsuarioActual;
import com.montesibericos.backend.servicio.EstadisticasServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/estadisticas")
public class EstadisticasControlador {

    @Autowired
    private EstadisticasServicio estadisticasServicio;

    @Autowired
    private UsuarioActual usuarioActual;

    // Mis estadisticas: siempre las del usuario que tiene la sesion, nunca las de otro
    @GetMapping("/mias")
    public EstadisticasRespuesta obtenerMias() {
        return estadisticasServicio.obtenerDeUsuario(usuarioActual.obtener().getIdUsuario());
    }
}
