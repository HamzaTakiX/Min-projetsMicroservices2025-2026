package com.docplatform.share.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO représentant un document (réponse du Document Service).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentDTO {
    private UUID id;
    private String titre;
    private UUID proprietaireId;
    private String statut;
}
