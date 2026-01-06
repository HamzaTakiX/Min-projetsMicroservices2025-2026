package com.docplatform.document.dto;

import com.docplatform.document.entity.Document.DocumentStatut;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * DTO pour la mise à jour d'un document.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Données pour mettre à jour un document existant")
public class UpdateDocumentDTO {

    @Size(min = 1, max = 255, message = "Le titre doit contenir entre 1 et 255 caractères")
    @Schema(description = "Nouveau titre du document", example = "Rapport annuel 2024 - Version 2")
    private String titre;

    @Schema(description = "Nouveau contenu du document")
    private String contenu;

    @Schema(description = "Type MIME du fichier", example = "application/pdf")
    private String typeMime;

    @Schema(description = "Nouveau statut du document", example = "ARCHIVE")
    private DocumentStatut statut;
}
