package com.docplatform.document.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;

import java.util.UUID;

/**
 * Feign Client pour communiquer avec le Share Service.
 * 
 * Permet de gérer les partages lors de la suppression de documents.
 */
@FeignClient(
    name = "share-service",
    fallback = ShareClientFallback.class
)
public interface ShareClient {

    /**
     * Révoque tous les partages d'un document.
     * Appelé automatiquement lors de la suppression d'un document.
     */
    @DeleteMapping("/api/shares/document/{documentId}/all")
    void revokeAllShares(
        @PathVariable("documentId") UUID documentId,
        @RequestHeader("X-User-Id") UUID requesterId
    );
}
