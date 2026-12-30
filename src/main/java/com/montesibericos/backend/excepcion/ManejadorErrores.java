package com.montesibericos.backend.excepcion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Traduce los errores de la base de datos y los fallos inesperados a respuestas claras.
// Extiende ResponseEntityExceptionHandler para que los errores normales de Spring
// (JSON mal formado, 403 de ResponseStatusException, etc.) sigan funcionando igual.
@RestControllerAdvice
public class ManejadorErrores extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ManejadorErrores.class);

    // Oracle pone el nombre de la restricción entre paréntesis: (ESQUEMA.NOMBRE)
    private static final Pattern RESTRICCION = Pattern.compile("\\(([^)]+)\\)");

    // Mensajes para las restricciones CHECK que ya conocemos
    private static final Map<String, String> MENSAJES_CHECK = Map.of(
            "VALIDACION_SERIE", "El número de serie solo admite letras mayúsculas y números, sin espacios ni guiones.",
            "VALIDACION_TIPO_ARMA", "Tipo de arma no válido. Valores permitidos: Rifle, Escopeta, Carabina, Pistola.",
            "VALIDACION_TIPO_PERMISO", "Tipo de permiso no válido. Valores permitidos: Licencia_Caza, Seguro_Caza, Permiso_Armas, Otro.",
            "VALIDACION_FECHAS", "La fecha de caducidad debe ser posterior a la de expedición.",
            "VALIDACION_DNI", "El DNI o NIE no tiene un formato válido.",
            "VALIDACION_EMAIL", "El email no tiene un formato válido.",
            "VALIDACION_TEL", "El teléfono no tiene un formato válido."
    );

    // Errores de la base de datos (duplicados, CHECK, claves ajenas...)
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> datosNoValidos(DataIntegrityViolationException ex) {
        String causa = String.valueOf(NestedExceptionUtils.getMostSpecificCause(ex).getMessage());
        log.warn("Error de integridad en la base de datos: {}", causa);

        if (causa.contains("ORA-00001")) {
            return error(HttpStatus.CONFLICT,
                    "Ya existe un registro con ese valor (por ejemplo, un número de serie o un email repetido).");
        }
        if (causa.contains("ORA-02290")) {
            String restriccion = nombreRestriccion(causa);
            String mensaje = MENSAJES_CHECK.get(restriccion);
            if (mensaje == null) {
                mensaje = "Algún dato no cumple el formato exigido"
                        + (restriccion.isEmpty() ? "." : " (" + restriccion + ").");
            }
            return error(HttpStatus.BAD_REQUEST, mensaje);
        }
        if (causa.contains("ORA-02291")) {
            return error(HttpStatus.BAD_REQUEST,
                    "La referencia indicada no existe (por ejemplo, un rececho o una publicación inexistente).");
        }
        if (causa.contains("ORA-02292")) {
            return error(HttpStatus.CONFLICT, "No se puede borrar porque tiene datos asociados.");
        }
        if (causa.contains("ORA-01400")) {
            return error(HttpStatus.BAD_REQUEST, "Falta algún dato obligatorio.");
        }
        if (causa.contains("ORA-12899")) {
            return error(HttpStatus.BAD_REQUEST, "Algún dato es demasiado largo.");
        }
        return error(HttpStatus.BAD_REQUEST, "Los datos enviados no son válidos.");
    }

    // Los servicios lanzan RuntimeException("... no encontrado con id ...") cuando algo no existe.
    // Eso es un 404. Cualquier otro fallo inesperado es un 500 sin detalles internos.
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Object> errorGeneral(RuntimeException ex) {
        String mensaje = ex.getMessage();
        if (mensaje != null && mensaje.contains("no encontrad")) {
            return error(HttpStatus.NOT_FOUND, mensaje);
        }
        log.error("Error inesperado", ex);
        return error(HttpStatus.INTERNAL_SERVER_ERROR,
                "Error interno del servidor. Inténtalo de nuevo más tarde.");
    }

    private String nombreRestriccion(String causa) {
        Matcher m = RESTRICCION.matcher(causa);
        if (m.find()) {
            String completo = m.group(1);
            return completo.substring(completo.lastIndexOf('.') + 1).toUpperCase();
        }
        return "";
    }

    private ResponseEntity<Object> error(HttpStatus estado, String mensaje) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, mensaje);
        return ResponseEntity.status(estado).body(problema);
    }
}