package com.docplatform.document.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.UUID;

/**
 * DTO pour la création d'un document.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Données pour créer un nouveau document")
public class CreateDocumentDTO {

    @NotBlank(message = "Le titre est obligatoire")
    @Size(min = 1, max = 255, message = "Le titre doit contenir entre 1 et 255 caractères")
    @Schema(description = "Titre du document", example = "Rapport annuel 2024", required = true)
    private String titre;

    @Schema(description = "Contenu textuel du document", example = "Ceci est le contenu du document...")
    private String contenu;

    @NotNull(message = "L'ID du propriétaire est obligatoire")
    @Schema(description = "ID du propriétaire du document", example = "550e8400-e29b-41d4-a716-446655440001", required = true)
    private UUID proprietaireId;

    @Schema(description = "Type MIME du fichier", example = "application/pdf")
    private String typeMime;

    @Schema(description = "Taille du fichier en bytes", example = "1024000")
    private Long taille;
}
