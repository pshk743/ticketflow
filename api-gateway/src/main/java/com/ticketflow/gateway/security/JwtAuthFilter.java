package com.ticketflow.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.util.List;

@Slf4j
@Component
public class JwtAuthFilter implements GlobalFilter {

    @Value("${jwt.secret}")
    private String secret;

    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/refresh"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getPath().value();
        log.info("JwtAuthFilter called for path: {}", path);

        var cleanedRequest = exchange.getRequest().mutate()
                .headers(headers -> {
                    headers.remove("X-User-Id");
                    headers.remove("X-User-Name");
                })
                .build();

        if (exchange.getRequest().getMethod() != null
                && "OPTIONS".equalsIgnoreCase(exchange.getRequest().getMethod().name())) {
            return chain.filter(exchange.mutate().request(cleanedRequest).build());
        }

        boolean isPublic = PUBLIC_PATHS.stream()
                .anyMatch(publicPath -> path.startsWith(publicPath));

        boolean isPublicConcertRead = "GET".equalsIgnoreCase(
                exchange.getRequest().getMethod() != null
                        ? exchange.getRequest().getMethod().name()
                        : "")
                && path.startsWith("/api/concerts");

        if (isPublic || isPublicConcertRead) {
            log.info("Public path accessed: {}", path);
            return chain.filter(exchange.mutate().request(cleanedRequest).build());
        }
        
        try {
            String token = extractToken(exchange.getRequest().getHeaders());

            if (token == null) {
                log.warn("Unauthorized access: missing JWT token for path: {}", path);
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            SecretKey key = Keys.hmacShaKeyFor(secret.getBytes());
            
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            Object tokenType = claims.get("type");
            if (tokenType != null && !"access".equals(tokenType)) {
                log.warn("Unauthorized access: non-access token used for path: {}", path);
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            Long userId = Long.parseLong(claims.getSubject());
            String username = (String) claims.get("username");

            log.debug("JWT validated for user: {} ({})", userId, username);

            var mutated = exchange.getRequest().mutate()
                    .header("X-User-Id", userId.toString())
                    .header("X-User-Name", username)
                    .build();

            return chain.filter(exchange.mutate().request(mutated).build());

        } catch (JwtException e) {
            log.warn("Unauthorized access: invalid JWT token for path: {} - {}", path, e.getMessage());
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        } catch (Exception e) {
            log.error("Authentication error for path: {}", path, e);
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    private String extractToken(HttpHeaders headers) {
        String authHeader = headers.getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
}

