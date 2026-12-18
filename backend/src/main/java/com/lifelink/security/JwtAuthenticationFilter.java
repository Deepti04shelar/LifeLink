
package com.lifelink.security;

import com.lifelink.entity.User;
import com.lifelink.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.io.IOException;
import java.util.Collections;
import java.util.Locale;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(
            JwtUtil jwtUtil,
            UserRepository userRepository) {

        this.jwtUtil = jwtUtil;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        // Continue if there is no Bearer token
        if (authHeader == null ||
                !authHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {

            // Extract email from JWT
            String email = jwtUtil.extractEmail(token);

            // Find user in database
            User user = userRepository.findByEmail(email)
                    .orElse(null);

            if (user != null &&
                    user.getRole() != null &&
                    SecurityContextHolder.getContext()
                            .getAuthentication() == null) {

                String role = user.getRole()
                        .trim()
                        .toUpperCase(Locale.ROOT);

                // Temporary debugging
                System.out.println("JWT USER EMAIL: " + email);
                System.out.println("JWT USER ROLE: " + role);

                SimpleGrantedAuthority authority =
                        new SimpleGrantedAuthority("ROLE_" + role);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                Collections.singletonList(authority)
                        );

                // Set authenticated user
                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);

                // Temporary debugging
                System.out.println("AUTHORITIES: " +
                        authentication.getAuthorities());
            }

        } catch (Exception e) {

            // Invalid or expired token
            System.out.println("JWT AUTHENTICATION ERROR: " +
                    e.getMessage());

            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
