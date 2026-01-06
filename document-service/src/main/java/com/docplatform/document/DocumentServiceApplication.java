package com.docplatform.document;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Document Service - Microservice de gestion des documents
 * 
 * Fournit les opérations CRUD pour les documents de la plateforme.
 * 
 * @author DocPlatform Team
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class DocumentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DocumentServiceApplication.class, args);
    }
}
