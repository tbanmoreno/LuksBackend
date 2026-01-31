package com.luksapp.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userIdentifier;

        // 1. Verificar si el header Authorization existe y empieza con "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Extraer el token (quitando el prefijo "Bearer ")
        jwt = authHeader.substring(7);

        // 3. Extraer el usuario del token (si es válido)
        try {
            userIdentifier = jwtService.extractUsername(jwt);
        } catch (Exception e) {
            // Si el token es inválido o expiró, continuamos sin autenticar
            // Spring Security rechazará la petición más adelante si la ruta es protegida
            filterChain.doFilter(request, response);
            return;
        }

        // 4. Si encontramos usuario y aún no está autenticado en el contexto actual
        if (userIdentifier != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            // Cargar detalles del usuario desde la BD
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(userIdentifier);

            // 5. Validar que el token corresponda al usuario y no haya expirado
            if (jwtService.isTokenValid(jwt, userDetails)) {

                // Crear el objeto de autenticación
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 6. REGISTRAR AL USUARIO COMO AUTENTICADO EN EL CONTEXTO
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // Continuar con la cadena de filtros
        filterChain.doFilter(request, response);
    }
}