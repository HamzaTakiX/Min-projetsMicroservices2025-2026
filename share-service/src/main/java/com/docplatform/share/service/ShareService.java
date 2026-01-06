package com.docplatform.share.service;

import com.docplatform.share.dto.AccessCheckDTO;
import com.docplatform.share.dto.CreateShareDTO;
import com.docplatform.share.dto.ShareDTO;
import com.docplatform.share.entity.Share.Permission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * Interface du service de gestion des partages.
 */
public interface ShareService {

    /**
     * Crée un nouveau partage de document.
     * 
     * RÈGLES MÉTIER:
     * - Le propriétaire doit être vérifié via document-service
     * - L'utilisateur cible doit exister (vérifié via user-service)
     * - Un utilisateur ne peut pas partager avec lui-même
     * - Un partage dupliqué met à jour les permissions
     */
    ShareDTO createShare(UUID requesterId, CreateShareDTO createDTO);

    /**
     * Récupère un partage par son ID.
     */
    ShareDTO getShareById(UUID id);

    /**
     * Récupère tous les partages d'un document.
     */
    Page<ShareDTO> getSharesByDocument(UUID documentId, Pageable pageable);

    /**
     * Récupère tous les documents partagés avec un utilisateur.
     */
    Page<ShareDTO> getSharesForUser(UUID userId, Pageable pageable);

    /**
     * Récupère tous les partages créés par un propriétaire.
     */
    Page<ShareDTO> getSharesByOwner(UUID ownerId, Pageable pageable);

    /**
     * Met à jour les permissions d'un partage.
     */
    ShareDTO updatePermission(UUID shareId, UUID requesterId, Permission newPermission);

    /**
     * Supprime un partage.
     */
    void deleteShare(UUID shareId, UUID requesterId);

    /**
     * Vérifie si un utilisateur a accès à un document.
     * 
     * RÈGLES MÉTIER:
     * - Le propriétaire a toujours accès ADMIN
     * - Un partage actif (non expiré) donne accès
     * - La permission doit être >= à la permission requise
     */
    AccessCheckDTO checkAccess(UUID documentId, UUID userId, Permission requiredPermission);

    /**
     * Vérifie si un utilisateur a accès (sans permission minimale requise).
     */
    AccessCheckDTO checkAccess(UUID documentId, UUID userId);

    /**
     * Révoque tous les partages d'un document.
     */
    void revokeAllShares(UUID documentId, UUID requesterId);

    /**
     * Récupère tous les partages du système (admin).
     */
    Page<ShareDTO> getAllShares(Pageable pageable);
}
