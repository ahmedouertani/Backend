package com.codeWithProjects.ecom.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.codeWithProjects.ecom.filtres.JwtRequestFilter;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class WebSecurityConfiguration {

    private final JwtRequestFilter authFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            .csrf().disable()
            .authorizeHttpRequests()
            // --- Public endpoints ---
            .requestMatchers("/authentificate", "/sign-up", "/order/**",
                             "/sign-up/prestataire", "/client/{id}",
                             "/prestataires", "/auth/prestataires/{id}",
                             "/clients/{userId}", "/images/**",
                             "/api/profile/**", "/bloquer/{id}", "/debloquer/{id}",
                    "/api/posts/**",
                             "/api/admin/service-media/**",
                             "/api/admin/**",
                             "/api/rendezvous/**", "/api/newsletter/**",
                             "/api/customer/**",
                             "/api/contact/**",
                             // ✅ Collabs open
                             "/api/collabs/**",
                             "/api/reservation-events/**"
                             ).permitAll()

            // --- Any other /api/** requires authentication ---
            .requestMatchers("/api/**",
                    "/api/comments/**").authenticated()

            .and()
            .sessionManagement()
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            .and()
            .addFilterBefore(authFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
