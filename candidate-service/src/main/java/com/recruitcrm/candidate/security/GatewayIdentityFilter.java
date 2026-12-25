package com.recruitcrm.candidate.security;

import com.recruitcrm.candidate.enums.UserRole;
import com.recruitcrm.candidate.util.JwtUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * Resolves the caller identity from either:
 * 1) Trusted headers propagated by the API Gateway (X-User-Id, X-User-Role, X-User-Email), OR
 * 2) Direct Bearer JWT token (useful when calling candidate-service directly in tests or local debugging).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class GatewayIdentityFilter extends OncePerRequestFilter {

    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_USER_ROLE = "X-User-Role";
    public static final String HEADER_USER_EMAIL = "X-User-Email";

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        AuthenticatedUser authenticatedUser = resolveFromGatewayHeaders(request);
        if (authenticatedUser == null) {
            authenticatedUser = resolveFromBearerToken(request);
        }

        if (authenticatedUser != null) {
            var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + authenticatedUser.role().name()));
            var authentication = new UsernamePasswordAuthenticationToken(authenticatedUser, null, authorities);
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

    private AuthenticatedUser resolveFromGatewayHeaders(HttpServletRequest request) {
        String userId = request.getHeader(HEADER_USER_ID);
        String role = request.getHeader(HEADER_USER_ROLE);
        String email = request.getHeader(HEADER_USER_EMAIL);
        if (userId == null || userId.isBlank() || role == null || role.isBlank()) {
            return null;
        }
        try {
            return new AuthenticatedUser(UUID.fromString(userId), email, UserRole.valueOf(role.toUpperCase()));
        } catch (IllegalArgumentException ex) {
            log.warn("Invalid gateway identity headers: userId={}, role={}", userId, role);
            return null;
        }
    }

    private AuthenticatedUser resolveFromBearerToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        String token = authHeader.substring(7).trim();
        try {
            Claims claims = jwtUtil.parseClaims(token);
            UUID userId = UUID.fromString(claims.getSubject());
            String email = claims.get("email", String.class);
            UserRole role = UserRole.valueOf(claims.get("role", String.class));
            return new AuthenticatedUser(userId, email, role);
        } catch (JwtException | IllegalArgumentException ex) {
            log.debug("Rejected invalid Bearer token: {}", ex.getMessage());
            return null;
        }
    }
}
