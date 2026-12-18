
package com.lifelink.security;

import com.lifelink.entity.User;
import com.lifelink.repository.UserRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;
import java.util.Locale;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserRepository userRepository;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            UserRepository userRepository) {

        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.userRepository = userRepository;
    }

    // Load users from PostgreSQL
    @Bean
    public UserDetailsService userDetailsService() {

        return email -> {

            User user = userRepository.findByEmail(email)
                    .orElseThrow(() ->
                            new UsernameNotFoundException(
                                    "User not found: " + email
                            )
                    );

            String role = user.getRole()
                    .trim()
                    .toUpperCase(Locale.ROOT);

            return org.springframework.security.core.userdetails.User
                    .withUsername(user.getEmail())
                    .password(user.getPassword())
                    .authorities("ROLE_" + role)
                    .build();
        };
    }

    // Security configuration
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                // Allow React frontend to communicate with backend
                .cors(cors ->
                        cors.configurationSource(corsConfigurationSource())
                )

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .exceptionHandling(exception ->
                        exception.authenticationEntryPoint(
                                new HttpStatusEntryPoint(
                                        HttpStatus.UNAUTHORIZED
                                )
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Public endpoints
                        .requestMatchers(
                                "/api/auth/**",
                                "/error"
                        ).permitAll()

                        // Donor search
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/donors/search"
                        ).permitAll()

                        // Donor profile
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/donors/profile"
                        ).hasRole("DONOR")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/donors/**"
                        ).hasRole("DONOR")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/donors/profile"
                        ).hasRole("DONOR")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/donors/availability"
                        ).hasRole("DONOR")

                        // Recipient creates blood requests
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/blood-requests"
                        ).hasRole("RECIPIENT")

                        // Recipient views own requests
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/blood-requests/my-requests"
                        ).hasRole("RECIPIENT")

                        // Donor views pending requests
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/blood-requests/pending"
                        ).hasRole("DONOR")

                        // Recipient cancels own requests
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/blood-requests/**"
                        ).hasRole("RECIPIENT")

                        // Donor submits response
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/donor-responses/**"
                        ).hasRole("DONOR")

                        // Recipient views responses
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/donor-responses/request/**"
                        ).hasRole("RECIPIENT")

                        // Admin endpoints
                        .requestMatchers(
                                "/api/admin/**"
                        ).hasRole("ADMIN")

                        // Block every unlisted endpoint
                        .anyRequest().denyAll()
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    // CORS configuration for React frontend
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of(
                "http://localhost:5173",
                "http://localhost:5174"
        ));

        configuration.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "DELETE",
                "OPTIONS"
        ));

        configuration.setAllowedHeaders(List.of(
                "Authorization",
                "Content-Type"
        ));

        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
