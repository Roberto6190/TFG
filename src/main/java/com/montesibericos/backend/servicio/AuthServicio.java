package com.montesibericos.backend.servicio;

import com.montesibericos.backend.dto.AuthResponse;
import com.montesibericos.backend.dto.LoginRequest;
import com.montesibericos.backend.dto.RegistroRequest;
import com.montesibericos.backend.repositorio.UsuarioRepositorio;
import com.montesibericos.backend.seguridad.JwtUtil;
import com.montesibericos.backend.tablas.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthServicio {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private UsuarioServicio usuarioServicio;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public AuthResponse login(LoginRequest peticion) {
        // Mismo mensaje si falla el email o la contraseña, para no dar pistas
        Usuario usuario = usuarioRepositorio.findByEmail(peticion.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Credenciales incorrectas"));

        if (!passwordEncoder.matches(peticion.getPassword(), usuario.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales incorrectas");
        }

        return crearRespuesta(usuario);
    }

    public AuthResponse registro(RegistroRequest peticion) {
        if (usuarioRepositorio.existsByEmail(peticion.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese email");
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(peticion.getNombre());
        usuario.setPrimerApellido(peticion.getPrimerApellido());
        usuario.setSegundoApellido(peticion.getSegundoApellido());
        usuario.setEmail(peticion.getEmail());
        usuario.setTelefono(peticion.getTelefono());
        usuario.setDni(peticion.getDni());

        // Quien se registra siempre es CAZADOR. El ADMIN se crea a mano en la base de datos
        usuario.setRol("CAZADOR");

        // registrar() encripta lo que haya en passwordHash, así que pasamos la contraseña en claro
        usuario.setPasswordHash(peticion.getPassword());

        Usuario guardado = usuarioServicio.registrar(usuario);
        return crearRespuesta(guardado);
    }

    private AuthResponse crearRespuesta(Usuario usuario) {
        String token = jwtUtil.generarToken(usuario.getEmail(), usuario.getRol());
        return new AuthResponse(token, usuario.getIdUsuario(), usuario.getNombre(), usuario.getRol());
    }
}