package com.docplatform.share.client;

import com.docplatform.share.client.dto.DocumentDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Fallback pour DocumentClient en cas d'indisponibilité du service.
 */
@Component
@Slf4j
public class DocumentClientFallback implements DocumentClient {

    @Override
    public DocumentDTO getDocument(UUID id) {
        log.warn("Document Service indisponible. Fallback pour document ID: {}", id);
        return null;
    }
}
