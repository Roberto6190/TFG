package com.montesibericos.backend.servicio;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import java.util.regex.Pattern;

@Service
public class ArchivoServicio {

    private static final long TAMANO_MAXIMO = 5L * 1024 * 1024; // 5 MB

    // Los nombres que generamos nosotros: un UUID y la extension. Cualquier otra cosa se rechaza,
    // asi nadie puede pedir "../../algo" para leer ficheros del servidor.
    private static final Pattern NOMBRE_VALIDO = Pattern.compile(
            "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png|webp)$");

    // Carpeta donde se guardan las fotos (se configura en application.properties)
    @Value("${app.uploads.dir:uploads}")
    private String directorio;

    // Guarda la foto y devuelve el nombre con el que ha quedado guardada
    public String guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se ha enviado ningún archivo");
        }
        if (archivo.getSize() > TAMANO_MAXIMO) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE,
                    "La imagen no puede pasar de 5 MB");
        }

        try {
            byte[] datos = archivo.getBytes();

            // No nos fiamos del nombre ni del tipo que dice el cliente: miramos los primeros bytes del fichero
            String extension = detectarExtension(datos);
            if (extension == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Solo se admiten imágenes JPG, PNG o WEBP");
            }

            String nombre = UUID.randomUUID() + "." + extension;
            Path carpeta = carpeta();
            Files.createDirectories(carpeta);
            Files.write(carpeta.resolve(nombre), datos);
            return nombre;

        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo guardar la imagen");
        }
    }

    // Busca una foto guardada
    public Resource cargar(String nombre) {
        if (nombre == null || !NOMBRE_VALIDO.matcher(nombre).matches()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada");
        }
        Path ruta = carpeta().resolve(nombre).normalize();
        if (!Files.isRegularFile(ruta)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Imagen no encontrada");
        }
        return new FileSystemResource(ruta);
    }

    // Tipo de contenido segun la extension (el nombre ya se ha validado en cargar)
    public MediaType tipoContenido(String nombre) {
        if (nombre.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }
        if (nombre.endsWith(".webp")) {
            return MediaType.parseMediaType("image/webp");
        }
        return MediaType.IMAGE_JPEG;
    }

    private Path carpeta() {
        return Paths.get(directorio).toAbsolutePath().normalize();
    }

    // Reconoce el formato por los primeros bytes: JPEG, PNG o WEBP. Si no es ninguno devuelve null
    private String detectarExtension(byte[] d) {
        if (d.length >= 3
                && (d[0] & 0xFF) == 0xFF && (d[1] & 0xFF) == 0xD8 && (d[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (d.length >= 8
                && (d[0] & 0xFF) == 0x89 && d[1] == 'P' && d[2] == 'N' && d[3] == 'G'
                && d[4] == 0x0D && d[5] == 0x0A && d[6] == 0x1A && d[7] == 0x0A) {
            return "png";
        }
        if (d.length >= 12
                && d[0] == 'R' && d[1] == 'I' && d[2] == 'F' && d[3] == 'F'
                && d[8] == 'W' && d[9] == 'E' && d[10] == 'B' && d[11] == 'P') {
            return "webp";
        }
        return null;
    }
}
