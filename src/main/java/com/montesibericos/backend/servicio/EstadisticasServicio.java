package com.montesibericos.backend.servicio;

import com.montesibericos.backend.dto.EstadisticasRespuesta;
import com.montesibericos.backend.repositorio.JornadaRepositorio;
import com.montesibericos.backend.repositorio.PiezaCobradaRepositorio;
import com.montesibericos.backend.tablas.Jornada;
import com.montesibericos.backend.tablas.PiezaCobrada;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class EstadisticasServicio {

    @Autowired
    private JornadaRepositorio jornadaRepositorio;

    @Autowired
    private PiezaCobradaRepositorio piezaCobradaRepositorio;

    public EstadisticasRespuesta obtenerDeUsuario(Long idUsuario) {
        List<Jornada> jornadas = jornadaRepositorio.findByUsuario_IdUsuario(idUsuario);
        List<PiezaCobrada> piezas = piezaCobradaRepositorio.findByJornada_Usuario_IdUsuario(idUsuario);

        // Cuantas piezas de cada especie
        Map<String, Long> porEspecie = piezas.stream()
                .collect(Collectors.groupingBy(PiezaCobrada::getEspecie, Collectors.counting()));

        // Cuantas piezas de cada tipo de trofeo
        Map<String, Long> porTrofeo = piezas.stream()
                .collect(Collectors.groupingBy(PiezaCobrada::getTipoTrofeo, Collectors.counting()));

        // Cuantas jornadas en cada mes (TreeMap = ordenado por la clave, "2026-11" antes que "2026-12")
        Map<String, Long> porMes = jornadas.stream()
                .collect(Collectors.groupingBy(
                        j -> YearMonth.from(j.getFechaJornada()).toString(),
                        TreeMap::new,
                        Collectors.counting()));

        LocalDate ultima = jornadas.stream()
                .map(Jornada::getFechaJornada)
                .max(LocalDate::compareTo)
                .orElse(null);

        return new EstadisticasRespuesta(
                jornadas.size(),
                piezas.size(),
                ultima,
                ordenarPorCantidad(porEspecie),
                ordenarPorCantidad(porTrofeo),
                porMes);
    }

    // Deja el mapa ordenado de mayor a menor cantidad
    private Map<String, Long> ordenarPorCantidad(Map<String, Long> mapa) {
        Map<String, Long> ordenado = new LinkedHashMap<>();
        mapa.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .forEachOrdered(e -> ordenado.put(e.getKey(), e.getValue()));
        return ordenado;
    }
}
