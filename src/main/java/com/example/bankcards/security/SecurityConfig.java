package com.example.bankcards.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String ADMIN = "ADMIN";

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config)
            throws
            Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("http://localhost:3000"));
        config.setAllowedMethods(List.of("*"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**",
                config);
        return source;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           JwtAuthenticationFilter jwtFilter)
            throws
            Exception {
        http
                .cors(c -> c.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/auth/**",
                                "/auth/register",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**",
                                "/actuator/**")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, "/cards").hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.PATCH, "/cards/*/block").hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.PATCH, "/cards/*/activate").hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.PATCH, "/users/*/role").hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.GET, "/cards").hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.GET, "/users").hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/cards/*").hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.DELETE, "/users/*").hasAuthority(ADMIN)
                        .requestMatchers("/admin/**")
                        .hasAuthority(ADMIN)
                        .requestMatchers(HttpMethod.POST, "/cards/transfer").authenticated()
                        .requestMatchers(HttpMethod.GET, "/cards/*/balance").authenticated()
                        .requestMatchers(HttpMethod.GET, "/cards/my-cards").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/users/profile").authenticated()
                        .anyRequest()
                        .authenticated()
                )
                .addFilterBefore(jwtFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
