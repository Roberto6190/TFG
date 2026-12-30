package com.montesibericos.backend.seguridad;

import com.montesibericos.backend.repositorio.UsuarioRepositorio;
import com.montesibericos.backend.tablas.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class UsuarioActual {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    // Devuelve el usuario que ha hecho la petición (el dueño del token)
    public Usuario obtener() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return usuarioRepositorio.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));
    }

    // Solo el ADMIN puede pasar
    public void exigirAdmin() {
        if (!"ADMIN".equals(obtener().getRol())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Solo el administrador puede hacer esto");
        }
    }

    // Pasa el dueño de los datos o el ADMIN
    public void exigirPropietarioOAdmin(Long idPropietario) {
        Usuario actual = obtener();
        boolean esPropietario = actual.getIdUsuario().equals(idPropietario);
        boolean esAdmin = "ADMIN".equals(actual.getRol());
        if (!esPropietario && !esAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No tienes permiso sobre estos datos");
        }
    }

    // Para decidir cosas distintas según sea ADMIN o no
    public boolean esAdmin() {
        return "ADMIN".equals(obtener().getRol());
    }
}