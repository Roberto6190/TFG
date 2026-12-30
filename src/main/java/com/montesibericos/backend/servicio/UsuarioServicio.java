package com.montesibericos.backend.servicio;

import com.montesibericos.backend.tablas.Usuario;
import com.montesibericos.backend.repositorio.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UsuarioServicio {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    public Usuario registrar(Usuario usuario) {
        usuario.setPasswordHash(passwordEncoder.encode(usuario.getPasswordHash()));
        return usuarioRepositorio.save(usuario);
    }

    public Usuario crear(Usuario usuario) {
        return registrar(usuario);
    }

    public Usuario obtenerPorId(Long id) {
        return usuarioRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con id: " + id));
    }

    public Usuario obtenerPorEmail(String email) {
        return usuarioRepositorio.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con email: " + email));
    }

    public List<Usuario> obtenerTodos() {
        return usuarioRepositorio.findAll();
    }

    public Usuario actualizar(Long id, Usuario datosNuevos) {
        Usuario usuarioExistente = obtenerPorId(id);
        usuarioExistente.setNombre(datosNuevos.getNombre());
        usuarioExistente.setPrimerApellido(datosNuevos.getPrimerApellido());
        usuarioExistente.setSegundoApellido(datosNuevos.getSegundoApellido());
        usuarioExistente.setTelefono(datosNuevos.getTelefono());
        usuarioExistente.setDni(datosNuevos.getDni());
        return usuarioRepositorio.save(usuarioExistente);
    }

    public void eliminar(Long id) {
        obtenerPorId(id);
        usuarioRepositorio.deleteById(id);
    }

    // Cambiar la contraseña de un usuario comprobando antes la actual.
    // Los fallos devuelven 400 (no 401) para que la app no confunda
    // "contraseña actual mal escrita" con "sesión caducada" y no te mande al login.
    public void cambiarPassword(Long idUsuario, String passwordActual, String passwordNueva) {
        if (passwordActual == null || passwordActual.isBlank()
                || passwordNueva == null || passwordNueva.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Debes indicar la contraseña actual y la nueva");
        }

        Usuario usuario = obtenerPorId(idUsuario);

        if (!passwordEncoder.matches(passwordActual, usuario.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña actual no es correcta");
        }
        if (passwordNueva.length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña nueva debe tener al menos 8 caracteres");
        }
        if (passwordActual.equals(passwordNueva)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La contraseña nueva debe ser distinta de la actual");
        }

        usuario.setPasswordHash(passwordEncoder.encode(passwordNueva));
        usuarioRepositorio.save(usuario);
    }
}
