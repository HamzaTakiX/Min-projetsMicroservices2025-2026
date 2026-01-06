package com.docplatform.share.dto;

import com.docplatform.share.entity.Share.Permission;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour créer un partage.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Données pour créer un partage de document")
public class CreateShareDTO {

    @NotNull(message = "L'ID du document est obligatoire")
    @Schema(description = "ID du document à partager", required = true)
    private UUID documentId;

    @NotNull(message = "L'ID de l'utilisateur est obligatoire")
    @Schema(description = "ID de l'utilisateur bénéficiaire", required = true)
    private UUID utilisateurId;

    @NotNull(message = "La permission est obligatoire")
    @Schema(description = "Permission à accorder (READ, WRITE, ADMIN)", example = "READ", required = true)
    private Permission permission;

    @Schema(description = "Message accompagnant le partage", example = "Voici le document demandé")
    private String message;

    @Schema(description = "Date d'expiration optionnelle")
    private LocalDateTime dateExpiration;
}
