package com.montesibericos.backend.servicio;

import com.montesibericos.backend.tablas.Notificacion;
import com.montesibericos.backend.tablas.Permisos;
import com.montesibericos.backend.repositorio.PermisosRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;

@Service
public class PermisosServicio {

    @Autowired
    private PermisosRepositorio permisosRepositorio;

    @Autowired
    private NotificacionServicio notificacionServicio;

    public Permisos crear(Permisos permiso) {
        return permisosRepositorio.save(permiso);
    }

    public List<Permisos> obtenerPorUsuario(Long idUsuario) {
        return permisosRepositorio.findByUsuario_IdUsuario(idUsuario);
    }

    public Permisos obtenerPorId(Long id) {
        return permisosRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Permiso no encontrado con id: " + id));
    }

    public Permisos actualizar(Long id, Permisos datosNuevos) {
        Permisos permisoExistente = obtenerPorId(id);

        // Si cambia la fecha de caducidad (por ejemplo, al renovar el permiso) los avisos
        // vuelven a empezar de cero; si no, el año siguiente no se avisaría de nada.
        if (!Objects.equals(permisoExistente.getFechaCaducidad(), datosNuevos.getFechaCaducidad())) {
            reiniciarAvisos(permisoExistente);
        }

        permisoExistente.setNota(datosNuevos.getNota());
        permisoExistente.setFechaCaducidad(datosNuevos.getFechaCaducidad());
        permisoExistente.setFechaExpedicion(datosNuevos.getFechaExpedicion());
        permisoExistente.setTipoPermiso(datosNuevos.getTipoPermiso());
        return permisosRepositorio.save(permisoExistente);
    }

    public void eliminar(Long id) {
        obtenerPorId(id);
        permisosRepositorio.deleteById(id);
    }

    // Se ejecuta sola todos los dias a las 08:00 (hora del servidor).
    // Crea una notificacion por cada permiso que entra en una nueva franja de aviso
    // (30, 20, 10, 5 o 1 dias) y devuelve cuantas ha creado.
    // Si el servidor estuvo apagado un dia, el aviso no se pierde: se manda al volver a funcionar.
    @Scheduled(cron = "0 0 8 * * *")
    @Transactional
    public int comprobarCaducidades() {
        LocalDate hoy = LocalDate.now();
        int avisos = 0;

        // Solo carga los permisos que caducan en los proximos 30 dias (no todos)
        List<Permisos> proximosACaducar = permisosRepositorio
                .findByFechaCaducidadBetween(hoy, hoy.plusDays(30));

        for (Permisos permiso : proximosACaducar) {
            long diasRestantes = ChronoUnit.DAYS.between(hoy, permiso.getFechaCaducidad());
            int franja = franjaDeAviso(diasRestantes);

            if (yaAvisado(permiso, franja)) {
                continue;
            }

            notificacionServicio.crear(crearAviso(permiso, diasRestantes));
            marcarAvisado(permiso, franja);
            permisosRepositorio.save(permiso);
            avisos++;
        }
        return avisos;
    }

    // A que franja pertenece un permiso segun los dias que le quedan: 1, 5, 10, 20 o 30
    private int franjaDeAviso(long diasRestantes) {
        if (diasRestantes <= 1) return 1;
        if (diasRestantes <= 5) return 5;
        if (diasRestantes <= 10) return 10;
        if (diasRestantes <= 20) return 20;
        return 30;
    }

    private boolean yaAvisado(Permisos permiso, int franja) {
        return switch (franja) {
            case 1 -> permiso.getNotificacionUnoDia() == 1;
            case 5 -> permiso.getNotificacionCincoDias() == 1;
            case 10 -> permiso.getNotificacionDiezDias() == 1;
            case 20 -> permiso.getNotificacionVeinteDias() == 1;
            default -> permiso.getNotificacionTreintaDias() == 1;
        };
    }

    // Marca la franja actual y todas las mas lejanas, para no avisar de "30 dias" cuando ya se avisó de "5 dias"
    private void marcarAvisado(Permisos permiso, int franja) {
        if (franja <= 1) permiso.setNotificacionUnoDia(1);
        if (franja <= 5) permiso.setNotificacionCincoDias(1);
        if (franja <= 10) permiso.setNotificacionDiezDias(1);
        if (franja <= 20) permiso.setNotificacionVeinteDias(1);
        permiso.setNotificacionTreintaDias(1);
    }

    private void reiniciarAvisos(Permisos permiso) {
        permiso.setNotificacionUnoDia(0);
        permiso.setNotificacionCincoDias(0);
        permiso.setNotificacionDiezDias(0);
        permiso.setNotificacionVeinteDias(0);
        permiso.setNotificacionTreintaDias(0);
    }

    // Redacta la notificacion
    private Notificacion crearAviso(Permisos permiso, long diasRestantes) {
        String nombre = nombreDelPermiso(permiso);
        String fecha = permiso.getFechaCaducidad().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        String cuando;
        if (diasRestantes <= 0) {
            cuando = "caduca hoy (" + fecha + ")";
        } else if (diasRestantes == 1) {
            cuando = "caduca mañana (" + fecha + ")";
        } else {
            cuando = "caduca el " + fecha + ", dentro de " + diasRestantes + " días";
        }

        Notificacion aviso = new Notificacion();
        aviso.setUsuario(permiso.getUsuario());
        aviso.setTipo("Permiso_Caducidad");
        aviso.setTitulo("Aviso de caducidad: " + nombre);
        aviso.setMensaje("Tu " + nombre + " " + cuando + ".");
        aviso.setFechaEnvio(LocalDateTime.now());
        return aviso;
    }

    private String nombreDelPermiso(Permisos permiso) {
        String tipo = permiso.getTipoPermiso();
        if ("Licencia_Caza".equals(tipo)) return "licencia de caza";
        if ("Seguro_Caza".equals(tipo)) return "seguro de caza";
        if ("Permiso_Armas".equals(tipo)) return "permiso de armas";
        if (permiso.getNota() != null && !permiso.getNota().isBlank()) return permiso.getNota();
        return "permiso";
    }
}
