package com.recruitcrm.gateway;

import com.recruitcrm.gateway.filter.JwtAuthGatewayFilter;
import com.recruitcrm.gateway.util.JwtUtil;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class JwtAuthGatewayFilterTest {

    private static final String SECRET = "test-gateway-jwt-secret-key-at-least-32-bytes!";
    private final JwtUtil jwtUtil = new JwtUtil(SECRET);
    private final JwtAuthGatewayFilter filter = new JwtAuthGatewayFilter(jwtUtil);

    @Test
    void publicAuthPath_bypassesJwtValidation_andStripsSpoofedHeaders() {
        MockServerHttpRequest request = MockServerHttpRequest.post("/api/v1/auth/login")
                .header(JwtAuthGatewayFilter.HEADER_USER_ROLE, "ADMIN")
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        AtomicReference<String> forwardedRole = new AtomicReference<>("NOT_SET");
        GatewayFilterChain chain = ex -> {
            forwardedRole.set(ex.getRequest().getHeaders().getFirst(JwtAuthGatewayFilter.HEADER_USER_ROLE));
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();
        assertNull(forwardedRole.get());
    }

    @Test
    void protectedPath_withoutToken_returns401() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/candidates").build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        filter.filter(exchange, ex -> Mono.empty()).block();
        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
    }

    @Test
    void protectedPath_withValidToken_propagatesIdentityHeaders() {
        String userId = UUID.randomUUID().toString();
        String token = Jwts.builder()
                .setSubject(userId)
                .claim("email", "admin@test.io")
                .claim("role", "ADMIN")
                .setIssuedAt(Date.from(Instant.now()))
                .setExpiration(Date.from(Instant.now().plusSeconds(3600)))
                .signWith(Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS256)
                .compact();

        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/candidates")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .build();
        MockServerWebExchange exchange = MockServerWebExchange.from(request);

        AtomicReference<String> forwardedUserId = new AtomicReference<>();
        AtomicReference<String> forwardedRole = new AtomicReference<>();
        GatewayFilterChain chain = ex -> {
            forwardedUserId.set(ex.getRequest().getHeaders().getFirst(JwtAuthGatewayFilter.HEADER_USER_ID));
            forwardedRole.set(ex.getRequest().getHeaders().getFirst(JwtAuthGatewayFilter.HEADER_USER_ROLE));
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();
        assertEquals(userId, forwardedUserId.get());
        assertEquals("ADMIN", forwardedRole.get());
    }
}
