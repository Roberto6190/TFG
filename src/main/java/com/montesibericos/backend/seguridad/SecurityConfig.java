package com.montesibericos.backend.seguridad;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    // Para encriptar las contraseñas (lo usa UsuarioServicio)
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // No usamos cookies ni sesiones: todo va por token
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sesion ->
                        sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Si no hay token válido, responder 401 (Flutter lo usa para ir al login)
                .exceptionHandling(e ->
                        e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))

                .authorizeHttpRequests(rutas -> rutas
                        // Login y registro: públicos
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        // Crear, editar y borrar ofertas y recechos: solo ADMIN
                        .requestMatchers(HttpMethod.POST, "/api/ofertas", "/api/ofertas/**",
                                "/api/recechos", "/api/recechos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/ofertas/**", "/api/recechos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/ofertas/**", "/api/recechos/**").hasRole("ADMIN")

                        // Ver la lista de todos los usuarios: solo ADMIN
                        .requestMatchers(HttpMethod.GET, "/api/usuarios").hasRole("ADMIN")

                        // Todo lo demás: cualquier usuario con token válido
                        .anyRequest().authenticated()
                )

                // Nuestro portero se pone antes del filtro de login normal
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}