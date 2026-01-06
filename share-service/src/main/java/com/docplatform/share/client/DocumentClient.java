package com.docplatform.share.client;

import com.docplatform.share.client.dto.DocumentDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

/**
 * Feign Client pour communiquer avec le Document Service.
 * 
 * Permet de vérifier l'existence et la propriété des documents.
 */
@FeignClient(
    name = "document-service",
    fallback = DocumentClientFallback.class
)
public interface DocumentClient {

    /**
     * Récupère un document par son ID.
     */
    @GetMapping("/api/documents/{id}")
    DocumentDTO getDocument(@PathVariable("id") UUID id);
}
