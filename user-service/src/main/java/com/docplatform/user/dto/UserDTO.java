package com.docplatform.user.dto;

import com.docplatform.user.entity.User.UserRole;
import com.docplatform.user.entity.User.UserStatut;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO pour la réponse User.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Représentation d'un utilisateur")
public class UserDTO {

    @Schema(description = "Identifiant unique de l'utilisateur")
    private UUID id;

    @Schema(description = "Nom de l'utilisateur", example = "Dupont")
    private String nom;

    @Schema(description = "Prénom de l'utilisateur", example = "Jean")
    private String prenom;

    @Schema(description = "Email de l'utilisateur", example = "jean.dupont@email.com")
    private String email;

    @Schema(description = "Numéro de téléphone", example = "+33612345678")
    private String telephone;

    @Schema(description = "URL de l'avatar")
    private String avatarUrl;

    @Schema(description = "Statut de l'utilisateur", example = "ACTIF")
    private UserStatut statut;

    @Schema(description = "Rôle de l'utilisateur", example = "USER")
    private UserRole role;

    @Schema(description = "Date de création du compte")
    private LocalDateTime dateCreation;
}
