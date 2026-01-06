package com.docplatform.gateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Filtre global pour la validation des tokens JWT.
 * 
 * Vérifie la présence et la validité du token JWT pour toutes les requêtes
 * sauf celles vers les endpoints publics (login, register, etc.).
 */
@Component
@Slf4j
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.header}")
    private String jwtHeader;

    @Value("${jwt.prefix}")
    private String jwtPrefix;

    // Endpoints publics qui ne nécessitent pas d'authentification
    // Mode DEMO: Tous les endpoints sont publics pour faciliter les tests
    private static final List<String> PUBLIC_ENDPOINTS = List.of(
        "/doc-platform/auth/login",
        "/doc-platform/auth/register",
        "/doc-platform/auth/refresh",
        "/doc-platform/auth/forgot-password",
        "/doc-platform/auth/verify-email",
        "/doc-platform/swagger-ui",
        "/doc-platform/v3/api-docs",
        "/doc-platform/documents/v3/api-docs",
        "/doc-platform/users/v3/api-docs",
        "/doc-platform/shares/v3/api-docs",
        // Demo mode: API endpoints publics
        "/doc-platform/documents",
        "/doc-platform/users",
        "/doc-platform/shares",
        "/actuator/health",
        "/actuator/info",
        "/fallback"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // Bypass pour les requêtes CORS preflight (OPTIONS)
        if (request.getMethod() == HttpMethod.OPTIONS) {
            return chain.filter(exchange);
        }

        // Bypass pour les endpoints publics
        if (isPublicEndpoint(path)) {
            return chain.filter(exchange);
        }

        // Vérifier la présence du header Authorization
        if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
            log.warn("Missing Authorization header for path: {}", path);
            return onError(exchange, "Missing Authorization header", HttpStatus.UNAUTHORIZED);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        
        if (authHeader == null || !authHeader.startsWith(jwtPrefix)) {
            log.warn("Invalid Authorization header format for path: {}", path);
            return onError(exchange, "Invalid Authorization header", HttpStatus.UNAUTHORIZED);
        }

        String token = authHeader.substring(jwtPrefix.length());

        try {
            // Valider le token JWT
            Claims claims = validateToken(token);
            
            // Ajouter les informations utilisateur aux headers pour les services downstream
            ServerHttpRequest modifiedRequest = request.mutate()
                .header("X-User-Id", claims.getSubject())
                .header("X-User-Email", claims.get("email", String.class))
                .header("X-User-Roles", claims.get("roles", String.class))
                .build();

            return chain.filter(exchange.mutate().request(modifiedRequest).build());

        } catch (ExpiredJwtException e) {
            log.warn("Expired JWT token for path: {}", path);
            return onError(exchange, "Token expired", HttpStatus.UNAUTHORIZED);
        } catch (MalformedJwtException | SignatureException e) {
            log.warn("Invalid JWT token for path: {}", path);
            return onError(exchange, "Invalid token", HttpStatus.UNAUTHORIZED);
        } catch (Exception e) {
            log.error("JWT validation error for path: {}", path, e);
            return onError(exchange, "Authentication error", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private boolean isPublicEndpoint(String path) {
        return PUBLIC_ENDPOINTS.stream().anyMatch(path::startsWith);
    }

    private Claims validateToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        
        return Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .getPayload();
    }

    private Mono<Void> onError(ServerWebExchange exchange, String message, HttpStatus status) {
        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().add("X-Error-Message", message);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        // Exécuter avant les autres filtres
        return -100;
    }
}
