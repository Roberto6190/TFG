package com.montesibericos.backend.controlador;

import com.montesibericos.backend.dto.ArchivoRespuesta;
import com.montesibericos.backend.servicio.ArchivoServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;

// Subir y ver fotos. Hace falta estar identificado (token) para las dos cosas.
@RestController
@RequestMapping("/api/archivos")
public class ArchivoControlador {

    @Autowired
    private ArchivoServicio archivoServicio;

    // Subir una foto: formulario "multipart" con un campo llamado "archivo".
    // Devuelve la url que luego se guarda en publicacion.imagenUrl o pieza.fotoUrl
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ArchivoRespuesta subir(@RequestParam("archivo") MultipartFile archivo) {
        String nombre = archivoServicio.guardar(archivo);
        return new ArchivoRespuesta("/api/archivos/" + nombre);
    }

    // Ver una foto. El nombre nunca cambia de contenido, asi que el movil puede guardarla en cache
    @GetMapping("/{nombre:.+}")
    public ResponseEntity<Resource> ver(@PathVariable String nombre) {
        Resource recurso = archivoServicio.cargar(nombre);
        return ResponseEntity.ok()
                .contentType(archivoServicio.tipoContenido(nombre))
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePrivate())
                .body(recurso);
    }
}
