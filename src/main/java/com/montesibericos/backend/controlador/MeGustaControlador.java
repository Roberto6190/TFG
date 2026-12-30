package com.montesibericos.backend.controlador;

import com.montesibericos.backend.dto.LikeRespuesta;
import com.montesibericos.backend.seguridad.UsuarioActual;
import com.montesibericos.backend.servicio.MeGustaServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Comparte la ruta base con PublicacionControlador, pero va aparte para no tocar esa clase
@RestController
@RequestMapping("/api/publicaciones")
public class MeGustaControlador {

    @Autowired
    private MeGustaServicio meGustaServicio;

    @Autowired
    private UsuarioActual usuarioActual;

    // Dar me gusta (el usuario es siempre el de la sesion, nunca uno que mande la app)
    @PostMapping("/{idPublicacion}/like")
    public LikeRespuesta darMeGusta(@PathVariable Long idPublicacion) {
        return meGustaServicio.darMeGusta(idPublicacion, usuarioActual.obtener());
    }

    // Quitar me gusta
    @DeleteMapping("/{idPublicacion}/like")
    public LikeRespuesta quitarMeGusta(@PathVariable Long idPublicacion) {
        return meGustaServicio.quitarMeGusta(idPublicacion, usuarioActual.obtener());
    }

    // Ids de las publicaciones que me gustan
    @GetMapping("/mis-likes")
    public List<Long> misLikes() {
        return meGustaServicio.idsPublicacionesQueLeGustan(usuarioActual.obtener().getIdUsuario());
    }
}
