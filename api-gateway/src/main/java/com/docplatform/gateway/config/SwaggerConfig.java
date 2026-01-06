package com.docplatform.gateway.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuration Swagger/OpenAPI pour l'API Gateway.
 * 
 * Agrège la documentation de tous les microservices sous /doc-platform.
 */
@Configuration
public class SwaggerConfig {

    @Value("${server.port:8080}")
    private int serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Document Platform API")
                .version("1.0.0")
                .description("""
                    API Gateway pour la plateforme de gestion de documents.
                    
                    ## Services disponibles
                    - **Document Service** - Gestion des documents
                    - **User Service** - Gestion des utilisateurs
                    - **Share Service** - Partage de documents
                    
                    ## Authentification
                    Toutes les requêtes (sauf /auth/login et /auth/register) 
                    nécessitent un token JWT dans le header Authorization.
                    """)
                .contact(new Contact()
                    .name("DocPlatform Team")
                    .email("support@docplatform.com")
                    .url("https://docplatform.com"))
                .license(new License()
                    .name("Apache 2.0")
                    .url("https://www.apache.org/licenses/LICENSE-2.0")))
            .servers(List.of(
                new Server()
                    .url("http://localhost:" + serverPort)
                    .description("Local Development Server"),
                new Server()
                    .url("https://api.docplatform.com")
                    .description("Production Server")))
            .components(new Components()
                .addSecuritySchemes("bearerAuth", new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("JWT token obtained from /doc-platform/auth/login")))
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }

    @Bean
    public GroupedOpenApi documentApi() {
        return GroupedOpenApi.builder()
            .group("documents")
            .pathsToMatch("/doc-platform/documents/**")
            .build();
    }

    @Bean
    public GroupedOpenApi userApi() {
        return GroupedOpenApi.builder()
            .group("users")
            .pathsToMatch("/doc-platform/users/**")
            .build();
    }

    @Bean
    public GroupedOpenApi shareApi() {
        return GroupedOpenApi.builder()
            .group("shares")
            .pathsToMatch("/doc-platform/shares/**")
            .build();
    }

    @Bean
    public GroupedOpenApi authApi() {
        return GroupedOpenApi.builder()
            .group("auth")
            .pathsToMatch("/doc-platform/auth/**")
            .build();
    }
}
