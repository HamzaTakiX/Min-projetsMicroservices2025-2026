package com.docplatform.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Contrôleur de fallback pour les Circuit Breakers.
 * 
 * Fournit des réponses de secours lorsqu'un service est indisponible.
 */
@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/auth")
    public Mono<ResponseEntity<Map<String, Object>>> authFallback() {
        return createFallbackResponse("Auth Service", "Authentication service is temporarily unavailable");
    }

    @GetMapping("/users")
    public Mono<ResponseEntity<Map<String, Object>>> usersFallback() {
        return createFallbackResponse("User Service", "User service is temporarily unavailable");
    }

    @GetMapping("/documents")
    public Mono<ResponseEntity<Map<String, Object>>> documentsFallback() {
        return createFallbackResponse("Document Service", "Document service is temporarily unavailable");
    }

    @GetMapping("/files")
    public Mono<ResponseEntity<Map<String, Object>>> filesFallback() {
        return createFallbackResponse("Storage Service", "Storage service is temporarily unavailable");
    }

    @GetMapping("/shares")
    public Mono<ResponseEntity<Map<String, Object>>> sharesFallback() {
        return createFallbackResponse("Sharing Service", "Sharing service is temporarily unavailable");
    }

    @GetMapping("/search")
    public Mono<ResponseEntity<Map<String, Object>>> searchFallback() {
        return createFallbackResponse("Search Service", "Search service is temporarily unavailable");
    }

    private Mono<ResponseEntity<Map<String, Object>>> createFallbackResponse(String service, String message) {
        Map<String, Object> response = Map.of(
            "status", "SERVICE_UNAVAILABLE",
            "service", service,
            "message", message,
            "timestamp", LocalDateTime.now().toString(),
            "suggestion", "Please try again later or contact support if the issue persists"
        );
        
        return Mono.just(ResponseEntity
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(response));
    }
}
