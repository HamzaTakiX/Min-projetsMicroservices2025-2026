package com.docplatform.share;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Share Service - Microservice de gestion du partage de documents
 * 
 * Gère les permissions d'accès aux documents entre utilisateurs.
 * Utilise Feign Clients pour communiquer avec document-service et user-service.
 * 
 * @author DocPlatform Team
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class ShareServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShareServiceApplication.class, args);
    }
}
