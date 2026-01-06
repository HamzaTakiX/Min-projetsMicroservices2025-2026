package com.docplatform.share.dto;

import com.docplatform.share.entity.Share.Permission;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour la réponse Share.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Représentation d'un partage de document")
public class ShareDTO {

    @Schema(description = "ID du partage")
    private UUID id;

    @Schema(description = "ID du document partagé")
    private UUID documentId;

    @Schema(description = "ID de l'utilisateur bénéficiaire")
    private UUID utilisateurId;

    @Schema(description = "ID du propriétaire du document")
    private UUID proprietaireId;

    @Schema(description = "Permission accordée", example = "READ")
    private Permission permission;

    @Schema(description = "Message accompagnant le partage")
    private String message;

    @Schema(description = "Date d'expiration du partage")
    private LocalDateTime dateExpiration;

    @Schema(description = "Date de création du partage")
    private LocalDateTime dateCreation;
}
