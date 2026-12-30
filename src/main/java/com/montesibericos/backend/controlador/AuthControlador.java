package com.montesibericos.backend.controlador;

import com.montesibericos.backend.dto.AuthResponse;
import com.montesibericos.backend.dto.LoginRequest;
import com.montesibericos.backend.dto.RegistroRequest;
import com.montesibericos.backend.servicio.AuthServicio;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthControlador {

    @Autowired
    private AuthServicio authServicio;

    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest peticion) {
        return ResponseEntity.ok(authServicio.login(peticion));
    }

    // POST /api/auth/registro
    @PostMapping("/registro")
    public ResponseEntity<AuthResponse> registro(@Valid @RequestBody RegistroRequest peticion) {
        return ResponseEntity.ok(authServicio.registro(peticion));
    }
}