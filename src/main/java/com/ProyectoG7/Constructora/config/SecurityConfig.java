package com.ProyectoG7.Constructora.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /** CLIENTE -> /mis-obras ; el resto -> /material/listado */
    @Bean
    public AuthenticationSuccessHandler successHandler() {
        return (request, response, authentication) -> {
            boolean esCliente = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_CLIENTE"));
            String destino = esCliente ? "/mis-obras" : "/material/listado";
            response.sendRedirect(request.getContextPath() + destino);
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            AuthenticationSuccessHandler successHandler) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Públicas
                .requestMatchers("/login", "/recuperar", "/restablecer", "/acceso-denegado", "/error",
                        "/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                // Solo ADMIN
                .requestMatchers("/usuario/**").hasRole("ADMIN")
                // BODEGUERO bloqueado de cotizaciones
                .requestMatchers("/cotizacion/**").hasAnyRole("ADMIN", "INGENIERO")
                .requestMatchers("/proyecto/**", "/obra/**").hasAnyRole("ADMIN", "INGENIERO")
                .requestMatchers("/material/**", "/solicitud/**")
                        .hasAnyRole("ADMIN", "INGENIERO", "BODEGUERO")
                // CLIENTE solo sus obras
                .requestMatchers("/cliente/**", "/mis-obras/**").hasAnyRole("ADMIN", "CLIENTE")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .successHandler(successHandler)
                .failureUrl("/login?error")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")               // POST (CSRF activo)
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            )
            .exceptionHandling(ex -> ex.accessDeniedPage("/acceso-denegado"));

        return http.build();
    }
}