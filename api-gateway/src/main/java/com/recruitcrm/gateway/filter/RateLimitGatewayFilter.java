package com.recruitcrm.gateway.filter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lightweight fixed-window rate limiter per authenticated user (or client IP for anonymous requests).
 * Swap this ConcurrentHashMap store for Redis RequestRateLimiter when running multiple gateway replicas.
 */
@Component
public class RateLimitGatewayFilter implements GlobalFilter, Ordered {

    private static final long WINDOW_MS = 60_000L;

    private final int maxRequestsPerMinute;
    private final ConcurrentHashMap<String, WindowCounter> buckets = new ConcurrentHashMap<>();

    public RateLimitGatewayFilter(
            @Value("${app.rate-limit.requests-per-minute:60}") int maxRequestsPerMinute
    ) {
        this.maxRequestsPerMinute = maxRequestsPerMinute;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        if (path.startsWith("/actuator/")) {
            return chain.filter(exchange);
        }

        String clientKey = resolveClientKey(exchange);
        long now = System.currentTimeMillis();

        WindowCounter counter = buckets.compute(clientKey, (key, existing) -> {
            if (existing == null || now - existing.windowStartMs >= WINDOW_MS) {
                return new WindowCounter(now, new AtomicInteger(1));
            }
            existing.count.incrementAndGet();
            return existing;
        });

        int used = counter.count.get();
        int remaining = Math.max(0, maxRequestsPerMinute - used);
        ServerHttpResponse response = exchange.getResponse();
        response.getHeaders().set("X-RateLimit-Limit", String.valueOf(maxRequestsPerMinute));
        response.getHeaders().set("X-RateLimit-Remaining", String.valueOf(remaining));

        if (used > maxRequestsPerMinute) {
            response.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
            response.getHeaders().set("Retry-After", "60");
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            String body = String.format(
                    "{\"timestamp\":\"%s\",\"status\":429,\"error\":\"Too Many Requests\",\"message\":\"Rate limit exceeded. Try again shortly.\",\"path\":\"%s\"}",
                    Instant.now(),
                    path
            );
            DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
            return response.writeWith(Mono.just(buffer));
        }

        return chain.filter(exchange);
    }

    private String resolveClientKey(ServerWebExchange exchange) {
        String userId = exchange.getRequest().getHeaders().getFirst(JwtAuthGatewayFilter.HEADER_USER_ID);
        if (userId != null && !userId.isBlank()) {
            return "user:" + userId;
        }
        var remoteAddress = exchange.getRequest().getRemoteAddress();
        return "ip:" + (remoteAddress != null ? remoteAddress.getAddress().getHostAddress() : "unknown");
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 3;
    }

    private record WindowCounter(long windowStartMs, AtomicInteger count) {
    }
}
