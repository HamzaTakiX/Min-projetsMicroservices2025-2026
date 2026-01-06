package com.docplatform.document.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration Swagger/OpenAPI pour le Document Service.
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI documentServiceOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Document Service API")
                .version("1.0.0")
                .description("""
                    API de gestion des documents pour la plateforme DocPlatform.
                    
                    ## Fonctionnalités
                    - Création, lecture, mise à jour et suppression de documents
                    - Recherche par titre
                    - Pagination des résultats
                    - Soft delete et hard delete
                    
                    ## Authentification
                    Toutes les requêtes nécessitent un token JWT valide.
                    """)
                .contact(new Contact()
                    .name("DocPlatform Team")
                    .email("support@docplatform.com"))
                .license(new License()
                    .name("Apache 2.0")
                    .url("https://www.apache.org/licenses/LICENSE-2.0")))
            .components(new Components()
                .addSecuritySchemes("bearerAuth", new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("Token JWT pour l'authentification")))
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
