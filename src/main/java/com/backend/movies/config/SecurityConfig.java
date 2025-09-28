package com.backend.movies.config;

import com.backend.movies.security.JwtFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // --- Rutas públicas ---
                // Registro y login de usuarios
                .requestMatchers(HttpMethod.POST, "/api/users").permitAll()
                .requestMatchers("/api/users/login").permitAll()

                // Registro y login de admins (temporal para pruebas)
                .requestMatchers(HttpMethod.POST, "/api/admins").permitAll()
                .requestMatchers("/api/admins/login").permitAll()

                // --- Rutas protegidas ---
                // Perfil de usuario
                .requestMatchers("/api/users/me").hasAuthority("USER")

                // Todo lo demás de usuarios solo lo manejan admins
                .requestMatchers("/api/users/**").hasAuthority("ADMIN")

                // Todo lo demás de admins requiere rol ADMIN
                .requestMatchers("/api/admins/**").hasAuthority("ADMIN")

                // Movies
                .requestMatchers(HttpMethod.GET, "/api/movies").hasAnyAuthority("USER", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/movies/**").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/movies/**").hasAuthority("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/movies/**").hasAuthority("ADMIN")

                // Todo lo demás requiere autenticación
                .anyRequest().authenticated()
            )
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));

        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}






