package com.montesibericos.backend.servicio;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.montesibericos.backend.dto.ClimaRespuesta;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ClimaServicio {

    // Open-Meteo no necesita clave. Ojo: su plan gratuito es solo para uso no comercial.
    private final RestClient cliente = RestClient.builder()
            .baseUrl("https://api.open-meteo.com")
            .build();

    public ClimaRespuesta obtenerClima(double latitud, double longitud) {
        if (latitud < -90 || latitud > 90 || longitud < -180 || longitud > 180) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Coordenadas fuera de rango (latitud entre -90 y 90, longitud entre -180 y 180)");
        }

        RespuestaOpenMeteo datos;
        try {
            datos = cliente.get()
                    .uri(uri -> uri.path("/v1/forecast")
                            .queryParam("latitude", latitud)
                            .queryParam("longitude", longitud)
                            .queryParam("current", "temperature_2m,wind_speed_10m,precipitation,weather_code")
                            .queryParam("daily", "temperature_2m_max,temperature_2m_min,precipitation_sum")
                            .queryParam("timezone", "auto")
                            .queryParam("forecast_days", 1)
                            .build())
                    .retrieve()
                    .body(RespuestaOpenMeteo.class);
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "No se pudo obtener el clima ahora mismo. Inténtalo más tarde.");
        }

        if (datos == null || datos.current() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                    "El servicio del clima no devolvió datos.");
        }

        Actual ahora = datos.current();
        Diario hoy = datos.daily();

        return new ClimaRespuesta(
                latitud,
                longitud,
                ahora.temperatura(),
                ahora.viento(),
                ahora.precipitacion(),
                ahora.codigo(),
                describir(ahora.codigo()),
                hoy == null ? null : primero(hoy.maxima()),
                hoy == null ? null : primero(hoy.minima()),
                hoy == null ? null : primero(hoy.lluvia())
        );
    }

    private Double primero(List<Double> lista) {
        return (lista == null || lista.isEmpty()) ? null : lista.get(0);
    }

    // Códigos WMO que usa Open-Meteo, resumidos en palabras
    private String describir(Integer codigo) {
        if (codigo == null) {
            return "Desconocido";
        }
        return switch (codigo) {
            case 0 -> "Despejado";
            case 1, 2 -> "Poco nuboso";
            case 3 -> "Nublado";
            case 45, 48 -> "Niebla";
            case 51, 53, 55, 56, 57 -> "Llovizna";
            case 61, 63, 65, 66, 67 -> "Lluvia";
            case 71, 73, 75, 77 -> "Nieve";
            case 80, 81, 82 -> "Chubascos";
            case 85, 86 -> "Chubascos de nieve";
            case 95, 96, 99 -> "Tormenta";
            default -> "Desconocido";
        };
    }

    // Así viene el JSON de Open-Meteo; solo cogemos lo que nos interesa
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RespuestaOpenMeteo(Actual current, Diario daily) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Actual(
            @JsonProperty("temperature_2m") Double temperatura,
            @JsonProperty("wind_speed_10m") Double viento,
            @JsonProperty("precipitation") Double precipitacion,
            @JsonProperty("weather_code") Integer codigo) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Diario(
            @JsonProperty("temperature_2m_max") List<Double> maxima,
            @JsonProperty("temperature_2m_min") List<Double> minima,
            @JsonProperty("precipitation_sum") List<Double> lluvia) {
    }
}
