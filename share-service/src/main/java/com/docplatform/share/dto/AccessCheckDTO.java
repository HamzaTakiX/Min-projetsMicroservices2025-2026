package com.docplatform.share.dto;

import com.docplatform.share.entity.Share.Permission;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * DTO pour la réponse de vérification d'accès.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Résultat de vérification d'accès à un document")
public class AccessCheckDTO {

    @Schema(description = "Indique si l'utilisateur a accès", example = "true")
    private boolean hasAccess;

    @Schema(description = "Permission de l'utilisateur (null si pas d'accès)")
    private Permission permission;

    @Schema(description = "Indique si l'utilisateur est le propriétaire", example = "false")
    private boolean isOwner;

    @Schema(description = "Message explicatif")
    private String message;

    /**
     * Factory pour accès accordé
     */
    public static AccessCheckDTO granted(Permission permission, boolean isOwner) {
        return AccessCheckDTO.builder()
                .hasAccess(true)
                .permission(permission)
                .isOwner(isOwner)
                .message(isOwner ? "Propriétaire du document" : "Accès accordé via partage")
                .build();
    }

    /**
     * Factory pour accès refusé
     */
    public static AccessCheckDTO denied(String reason) {
        return AccessCheckDTO.builder()
                .hasAccess(false)
                .permission(null)
                .isOwner(false)
                .message(reason)
                .build();
    }
}
