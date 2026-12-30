package com.montesibericos.backend.controlador;

import com.montesibericos.backend.seguridad.UsuarioActual;
import com.montesibericos.backend.servicio.PermisosServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Lanzar la revision de caducidades a mano (solo ADMIN). Sirve para probar y para la demo del TFG:
// en el dia a dia la tarea se ejecuta sola cada manana a las 08:00.
@RestController
@RequestMapping("/api/permisos")
public class CaducidadControlador {

    @Autowired
    private PermisosServicio permisosServicio;

    @Autowired
    private UsuarioActual usuarioActual;

    @PostMapping("/comprobar-caducidades")
    public Map<String, Integer> comprobarCaducidades() {
        usuarioActual.exigirAdmin();
        return Map.of("notificacionesCreadas", permisosServicio.comprobarCaducidades());
    }
}
