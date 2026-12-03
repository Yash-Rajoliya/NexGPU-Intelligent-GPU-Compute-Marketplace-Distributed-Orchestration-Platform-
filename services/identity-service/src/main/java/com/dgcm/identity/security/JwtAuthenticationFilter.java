package com.dgcm.identity.api.security;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenService jwtTokenService;

    public JwtAuthenticationFilter(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorization =
            request.getHeader("Authorization");

        if (authorization == null ||
            !authorization.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token =
            authorization.substring("Bearer ".length()).trim();

        jwtTokenService.parse(token)
            .ifPresent(claims -> {
                UUID userId = claims.userId();

                List<SimpleGrantedAuthority> authorities =
                    claims.roles().stream()
                        .map(role ->
                            new SimpleGrantedAuthority("ROLE_" + role))
                        .toList();

                UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                        userId.toString(),
                        null,
                        authorities);

                authentication.setDetails(claims.tenantId());

                SecurityContextHolder
                    .getContext()
                    .setAuthentication(authentication);
            });

        filterChain.doFilter(request, response);
    }
}