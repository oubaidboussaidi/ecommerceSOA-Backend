package com.app.EcommerceSOA.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

        private final JwtAuthFilter jwtAuthFilter;

        @Bean
        public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
                http
                                .csrf(csrf -> csrf.disable())

                                // 🔥 Let global CorsConfig handle CORS (DO NOT DISABLE IT)
                                .cors(cors -> {
                                })

                                .authorizeHttpRequests(auth -> auth

                                                // PUBLIC ROUTES
                                                .requestMatchers(
                                                                "/api/auth/register",
                                                                "/api/auth/login",
                                                                "/api/auth/verify",
                                                                "/api/auth/google")
                                                .permitAll()

                                                // USER ROUTES
                                                .requestMatchers(
                                                                "/api/user/favorites/**",
                                                                "/api/user/update",
                                                                "/api/user/change-password",
                                                                "/api/orders/**")
                                                .hasAnyAuthority("USER", "ADMIN", "SELLER")

                                                // ADMIN ROUTES
                                                .requestMatchers(
                                                                "/api/admin/**")
                                                .hasAuthority("ADMIN")

                                                // PRODUCT ROUTES
                                                .requestMatchers(org.springframework.http.HttpMethod.GET,
                                                                "/api/products/**")
                                                .permitAll()
                                                .requestMatchers(org.springframework.http.HttpMethod.POST,
                                                                "/api/products/**")
                                                .hasAnyAuthority("ADMIN", "SELLER")
                                                .requestMatchers(org.springframework.http.HttpMethod.PUT,
                                                                "/api/products/**")
                                                .hasAnyAuthority("ADMIN", "SELLER")
                                                .requestMatchers(org.springframework.http.HttpMethod.DELETE,
                                                                "/api/products/**")
                                                .hasAnyAuthority("ADMIN", "SELLER")

                                                // CATEGORY ROUTES
                                                .requestMatchers(org.springframework.http.HttpMethod.GET,
                                                                "/api/categories/**")
                                                .permitAll()
                                                .requestMatchers(org.springframework.http.HttpMethod.POST,
                                                                "/api/categories/**")
                                                .hasAnyAuthority("ADMIN", "SELLER")

                                                .anyRequest().authenticated())
                                .formLogin(f -> f.disable())
                                .httpBasic(h -> h.disable());

                http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

                return http.build();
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
