package com.docplatform.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API Gateway - Point d'entrée unique de la plateforme
 * 
 * Responsabilités:
 * - Routing vers les microservices
 * - Authentification JWT
 * - Rate Limiting
 * - Circuit Breaker
 * - Load Balancing
 * 
 * @author DocPlatform Team
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
