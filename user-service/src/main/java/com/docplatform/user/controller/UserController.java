package com.docplatform.user.controller;

import com.docplatform.user.dto.CreateUserDTO;
import com.docplatform.user.dto.UpdateUserDTO;
import com.docplatform.user.dto.UserDTO;
import com.docplatform.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

/**
 * Contrôleur REST pour la gestion des utilisateurs.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Users", description = "API de gestion des utilisateurs")
public class UserController {

    private final UserService userService;

    @PostMapping
    @Operation(summary = "Créer un utilisateur", description = "Crée un nouvel utilisateur avec email unique")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Utilisateur créé",
                content = @Content(schema = @Schema(implementation = UserDTO.class))),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "409", description = "Email déjà utilisé")
    })
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody CreateUserDTO createDTO) {
        log.info("Requête de création d'utilisateur: {}", createDTO.getEmail());
        UserDTO createdUser = userService.createUser(createDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un utilisateur", description = "Récupère un utilisateur par son ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Utilisateur trouvé"),
        @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    public ResponseEntity<UserDTO> getUser(@Parameter(description = "ID de l'utilisateur") @PathVariable UUID id) {
        log.debug("Requête de récupération de l'utilisateur: {}", id);
        UserDTO user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Récupérer par email", description = "Récupère un utilisateur par son email")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Utilisateur trouvé"),
        @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    public ResponseEntity<UserDTO> getUserByEmail(@Parameter(description = "Email de l'utilisateur") @PathVariable String email) {
        log.debug("Requête de récupération par email: {}", email);
        UserDTO user = userService.getUserByEmail(email);
        return ResponseEntity.ok(user);
    }

    @GetMapping
    @Operation(summary = "Lister les utilisateurs", description = "Récupère tous les utilisateurs avec pagination")
    public ResponseEntity<Page<UserDTO>> getAllUsers(
            @PageableDefault(size = 20, sort = "nom") Pageable pageable) {
        log.debug("Requête de liste des utilisateurs");
        Page<UserDTO> users = userService.getAllUsers(pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/search")
    @Operation(summary = "Rechercher des utilisateurs", description = "Recherche par nom ou prénom")
    public ResponseEntity<Page<UserDTO>> searchUsers(
            @Parameter(description = "Terme de recherche") @RequestParam String q,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Requête de recherche: {}", q);
        Page<UserDTO> users = userService.searchUsers(q, pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/check-email")
    @Operation(summary = "Vérifier disponibilité email", description = "Vérifie si un email est disponible")
    public ResponseEntity<Map<String, Boolean>> checkEmailAvailability(
            @Parameter(description = "Email à vérifier") @RequestParam String email) {
        boolean available = userService.isEmailAvailable(email);
        return ResponseEntity.ok(Map.of("available", available));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un utilisateur", description = "Met à jour les informations d'un utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Utilisateur mis à jour"),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé"),
        @ApiResponse(responseCode = "409", description = "Email déjà utilisé")
    })
    public ResponseEntity<UserDTO> updateUser(
            @Parameter(description = "ID de l'utilisateur") @PathVariable UUID id,
            @Valid @RequestBody UpdateUserDTO updateDTO) {
        log.info("Requête de mise à jour de l'utilisateur: {}", id);
        UserDTO updatedUser = userService.updateUser(id, updateDTO);
        return ResponseEntity.ok(updatedUser);
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Désactiver un utilisateur", description = "Désactive un compte utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Utilisateur désactivé"),
        @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    public ResponseEntity<Void> deactivateUser(@Parameter(description = "ID de l'utilisateur") @PathVariable UUID id) {
        log.info("Requête de désactivation: {}", id);
        userService.deactivateUser(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un utilisateur", description = "Supprime définitivement un utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Utilisateur supprimé"),
        @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    public ResponseEntity<Void> deleteUser(@Parameter(description = "ID de l'utilisateur") @PathVariable UUID id) {
        log.warn("Requête de suppression: {}", id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
