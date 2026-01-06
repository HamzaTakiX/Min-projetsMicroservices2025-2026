package com.docplatform.document.dto;

import com.docplatform.document.entity.Document.DocumentStatut;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour la réponse Document.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Représentation d'un document")
public class DocumentDTO {

    @Schema(description = "Identifiant unique du document", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID id;

    @Schema(description = "Titre du document", example = "Rapport annuel 2024")
    private String titre;

    @Schema(description = "Contenu textuel du document")
    private String contenu;

    @Schema(description = "ID du propriétaire du document", example = "550e8400-e29b-41d4-a716-446655440001")
    private UUID proprietaireId;

    @Schema(description = "Type MIME du fichier", example = "application/pdf")
    private String typeMime;

    @Schema(description = "Taille du fichier en bytes", example = "1024000")
    private Long taille;

    @Schema(description = "Statut du document", example = "ACTIF")
    private DocumentStatut statut;

    @Schema(description = "Date de création")
    private LocalDateTime dateCreation;

    @Schema(description = "Date de dernière modification")
    private LocalDateTime dateModification;
}
