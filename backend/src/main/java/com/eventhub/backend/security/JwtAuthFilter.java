package com.eventhub.backend.security;

import com.eventhub.backend.entity.Rol;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    private final JwtService jwtService;

    public JwtAuthFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header == null) {
            log.debug("JWT: Authorization başlığı yok -> {} {}", request.getMethod(), request.getRequestURI());        } else if (!header.startsWith("Bearer ")) {
            log.warn("JWT: Başlık 'Bearer ' ile başlamıyor -> {}", request.getRequestURI());
        } else {
            try {
                Claims claims = jwtService.tokenCoz(header.substring(7).trim());

                Long id = Long.valueOf(claims.getSubject());
                String email = claims.get("email", String.class);
                Rol rol = Rol.valueOf(claims.get("rol", String.class));

                GirisYapanKullanici kimlik = new GirisYapanKullanici(id, email, rol);

                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                        kimlik, null, List.of(new SimpleGrantedAuthority("ROLE_" + rol.name())));

                SecurityContextHolder.getContext().setAuthentication(auth);
                log.info("JWT: doğrulandı -> {} ({})", email, rol);
            } catch (Exception e) {
                log.warn("JWT: token reddedildi -> {}: {}", e.getClass().getSimpleName(), e.getMessage());
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}