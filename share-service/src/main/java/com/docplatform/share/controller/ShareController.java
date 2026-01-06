package com.docplatform.share.controller;

import com.docplatform.share.dto.AccessCheckDTO;
import com.docplatform.share.dto.CreateShareDTO;
import com.docplatform.share.dto.ShareDTO;
import com.docplatform.share.entity.Share.Permission;
import com.docplatform.share.service.ShareService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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

import java.util.UUID;

/**
 * Contrôleur REST pour la gestion des partages de documents.
 */
@RestController
@RequestMapping("/api/shares")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Shares", description = "API de gestion des partages de documents")
public class ShareController {

    private final ShareService shareService;

    @PostMapping
    @Operation(summary = "Créer un partage", description = "Partage un document avec un utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Partage créé"),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "403", description = "Non autorisé à partager"),
        @ApiResponse(responseCode = "404", description = "Document ou utilisateur non trouvé")
    })
    public ResponseEntity<ShareDTO> createShare(
            @Parameter(description = "ID de l'utilisateur qui partage (propriétaire)")
            @RequestHeader("X-User-Id") UUID requesterId,
            @Valid @RequestBody CreateShareDTO createDTO) {
        log.info("Requête de création de partage par: {}", requesterId);
        ShareDTO share = shareService.createShare(requesterId, createDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(share);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un partage", description = "Récupère les détails d'un partage")
    public ResponseEntity<ShareDTO> getShare(@PathVariable UUID id) {
        return ResponseEntity.ok(shareService.getShareById(id));
    }

    @GetMapping("/document/{documentId}")
    @Operation(summary = "Partages d'un document", description = "Liste tous les partages d'un document")
    public ResponseEntity<Page<ShareDTO>> getSharesByDocument(
            @PathVariable UUID documentId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(shareService.getSharesByDocument(documentId, pageable));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Documents partagés avec un utilisateur", 
               description = "Liste tous les documents partagés avec un utilisateur")
    public ResponseEntity<Page<ShareDTO>> getSharesForUser(
            @PathVariable UUID userId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(shareService.getSharesForUser(userId, pageable));
    }

    @GetMapping("/my-shares")
    @Operation(summary = "Mes documents partagés", description = "Documents partagés avec l'utilisateur courant")
    public ResponseEntity<Page<ShareDTO>> getMyShares(
            @RequestHeader("X-User-Id") UUID userId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(shareService.getSharesForUser(userId, pageable));
    }

    @GetMapping("/by-owner")
    @Operation(summary = "Partages créés par l'utilisateur", 
               description = "Liste tous les partages créés par l'utilisateur courant (documents qu'il a partagés avec d'autres)")
    public ResponseEntity<Page<ShareDTO>> getSharesByOwner(
            @RequestHeader("X-User-Id") UUID ownerId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(shareService.getSharesByOwner(ownerId, pageable));
    }

    @GetMapping("/admin/all")
    @Operation(summary = "[ADMIN] Tous les partages", 
               description = "Liste tous les partages du système (admin uniquement)")
    public ResponseEntity<Page<ShareDTO>> getAllShares(
            @PageableDefault(size = 1000) Pageable pageable) {
        return ResponseEntity.ok(shareService.getAllShares(pageable));
    }

    // ==========================================
    // ENDPOINT checkAccess - Point clé du service
    // ==========================================

    @GetMapping("/check-access")
    @Operation(summary = "Vérifier l'accès", 
               description = "Vérifie si un utilisateur a accès à un document avec une permission spécifique")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Résultat de la vérification")
    })
    public ResponseEntity<AccessCheckDTO> checkAccess(
            @Parameter(description = "ID du document") @RequestParam UUID documentId,
            @Parameter(description = "ID de l'utilisateur") @RequestParam UUID userId,
            @Parameter(description = "Permission requise (optionnel)") @RequestParam(required = false) Permission permission) {
        log.debug("Vérification accès - Doc: {}, User: {}, Perm: {}", documentId, userId, permission);
        AccessCheckDTO result = shareService.checkAccess(documentId, userId, permission);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/has-access")
    @Operation(summary = "A accès ?", description = "Vérifie simplement si un utilisateur a accès")
    public ResponseEntity<Boolean> hasAccess(
            @RequestParam UUID documentId,
            @RequestParam UUID userId) {
        AccessCheckDTO result = shareService.checkAccess(documentId, userId);
        return ResponseEntity.ok(result.isHasAccess());
    }

    // ==========================================

    @PatchMapping("/{id}/permission")
    @Operation(summary = "Modifier la permission", description = "Modifie la permission d'un partage existant")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Permission modifiée"),
        @ApiResponse(responseCode = "403", description = "Non autorisé"),
        @ApiResponse(responseCode = "404", description = "Partage non trouvé")
    })
    public ResponseEntity<ShareDTO> updatePermission(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID requesterId,
            @RequestParam Permission permission) {
        ShareDTO updated = shareService.updatePermission(id, requesterId, permission);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un partage", description = "Révoque un partage")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Partage supprimé"),
        @ApiResponse(responseCode = "403", description = "Non autorisé"),
        @ApiResponse(responseCode = "404", description = "Partage non trouvé")
    })
    public ResponseEntity<Void> deleteShare(
            @PathVariable UUID id,
            @RequestHeader("X-User-Id") UUID requesterId) {
        shareService.deleteShare(id, requesterId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/document/{documentId}/all")
    @Operation(summary = "Révoquer tous les partages", description = "Révoque tous les partages d'un document")
    public ResponseEntity<Void> revokeAllShares(
            @PathVariable UUID documentId,
            @RequestHeader("X-User-Id") UUID requesterId) {
        shareService.revokeAllShares(documentId, requesterId);
        return ResponseEntity.noContent().build();
    }
}
