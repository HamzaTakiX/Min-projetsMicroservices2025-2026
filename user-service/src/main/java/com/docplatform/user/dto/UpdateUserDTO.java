package com.docplatform.user.dto;

import com.docplatform.user.entity.User.UserRole;
import com.docplatform.user.entity.User.UserStatut;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * DTO pour la mise à jour d'un utilisateur.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Données pour mettre à jour un utilisateur")
public class UpdateUserDTO {

    @Size(min = 2, max = 100, message = "Le nom doit contenir entre 2 et 100 caractères")
    @Schema(description = "Nouveau nom de l'utilisateur", example = "Martin")
    private String nom;

    @Size(max = 100, message = "Le prénom ne peut pas dépasser 100 caractères")
    @Schema(description = "Nouveau prénom de l'utilisateur", example = "Pierre")
    private String prenom;

    @Email(message = "L'email doit être valide")
    @Size(max = 255, message = "L'email ne peut pas dépasser 255 caractères")
    @Schema(description = "Nouvel email de l'utilisateur", example = "pierre.martin@email.com")
    private String email;

    @Size(max = 20, message = "Le téléphone ne peut pas dépasser 20 caractères")
    @Schema(description = "Nouveau numéro de téléphone", example = "+33698765432")
    private String telephone;

    @Schema(description = "URL de l'avatar")
    private String avatarUrl;

    @Schema(description = "Nouveau statut de l'utilisateur", example = "ACTIF")
    private UserStatut statut;

    @Schema(description = "Nouveau rôle de l'utilisateur", example = "ADMIN")
    private UserRole role;
}
