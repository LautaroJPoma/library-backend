package com.lautaro.library.security;

import com.lautaro.library.service.CustomUserDetailsService;
import com.lautaro.library.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT authentication filter executed once per request.
 *
 * <p>This filter:
 * <ul>
 *     <li>Extracts the Authorization header</li>
 *     <li>Validates and parses the JWT token</li>
 *     <li>Loads the corresponding user</li>
 *     <li>Sets the authentication in the SecurityContext</li>
 * </ul>
 *
 * <p>If no valid token is present, the request continues without authentication.</p>
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService customUserDetailsService;

    /**
     * Performs JWT validation and sets the authentication context.
     *
     * <p>If a Bearer token is found in the Authorization header:
     * <ul>
     *     <li>The username is extracted from the token</li>
     *     <li>User details are loaded from the database</li>
     *     <li>An authenticated {@link UsernamePasswordAuthenticationToken}
     *     is created and stored in the SecurityContext</li>
     * </ul>
     *
     * If the token is missing or invalid, the filter simply delegates
     * to the next filter in the chain.</p>
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);
        String username = jwtService.extractUsername(token);

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

            SecurityContextHolder.getContext().setAuthentication(authToken);
        }

        filterChain.doFilter(request, response);
    }
}