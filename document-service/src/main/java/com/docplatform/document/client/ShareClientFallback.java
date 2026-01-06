package com.docplatform.document.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Fallback implementation for ShareClient.
 * 
 * Utilisé lorsque le share-service est indisponible.
 * Log un avertissement mais ne fait pas échouer la suppression du document.
 */
@Component
@Slf4j
public class ShareClientFallback implements ShareClient {

    @Override
    public void revokeAllShares(UUID documentId, UUID requesterId) {
        log.warn("Share service est indisponible. Impossible de révoquer les partages pour le document: {}", documentId);
        // Ne fait pas échouer l'opération - le document sera quand même supprimé
        // Les partages orphelins seront nettoyés plus tard ou lors du prochain accès
    }
}
