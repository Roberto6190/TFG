package com.montesibericos.backend.controlador;

import com.montesibericos.backend.dto.CambioPasswordRequest;
import com.montesibericos.backend.seguridad.UsuarioActual;
import com.montesibericos.backend.servicio.UsuarioServicio;
import com.montesibericos.backend.tablas.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioControlador {

    @Autowired
    private UsuarioServicio usuarioServicio;

    @Autowired
    private UsuarioActual usuarioActual;

    @GetMapping
    public List<Usuario> obtenerTodos() {
        usuarioActual.exigirAdmin();
        return usuarioServicio.obtenerTodos();
    }

    // Mi propio perfil: la app lo llama nada más entrar para saber quién soy
    @GetMapping("/me")
    public ResponseEntity<Usuario> obtenerMiPerfil() {
        return ResponseEntity.ok(usuarioActual.obtener());
    }

    // Cambiar mi contraseña (hay que mandar la actual y la nueva)
    @PutMapping("/me/password")
    public ResponseEntity<Void> cambiarPassword(@RequestBody CambioPasswordRequest peticion) {
        usuarioServicio.cambiarPassword(usuarioActual.obtener().getIdUsuario(),
                peticion.getPasswordActual(), peticion.getPasswordNueva());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> obtenerPorId(@PathVariable Long id) {
        usuarioActual.exigirPropietarioOAdmin(id);
        return ResponseEntity.ok(usuarioServicio.obtenerPorId(id));
    }

    // Crear usuarios "a mano" (con rol) solo lo hace un ADMIN. El registro normal es /api/auth/registro
    @PostMapping
    public ResponseEntity<Usuario> crear(@RequestBody Usuario usuario) {
        usuarioActual.exigirAdmin();
        usuario.setIdUsuario(null);
        return ResponseEntity.ok(usuarioServicio.crear(usuario));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Usuario> actualizar(@PathVariable Long id,
                                              @RequestBody Usuario usuario) {
        usuarioActual.exigirPropietarioOAdmin(id);
        return ResponseEntity.ok(usuarioServicio.actualizar(id, usuario));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        usuarioActual.exigirPropietarioOAdmin(id);
        usuarioServicio.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
