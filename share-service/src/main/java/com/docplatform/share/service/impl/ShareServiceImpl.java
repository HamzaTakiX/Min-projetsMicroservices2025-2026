package com.docplatform.share.service.impl;

import com.docplatform.share.client.DocumentClient;
import com.docplatform.share.client.UserClient;
import com.docplatform.share.client.dto.DocumentDTO;
import com.docplatform.share.client.dto.UserDTO;
import com.docplatform.share.dto.AccessCheckDTO;
import com.docplatform.share.dto.CreateShareDTO;
import com.docplatform.share.dto.ShareDTO;
import com.docplatform.share.entity.Share;
import com.docplatform.share.entity.Share.Permission;
import com.docplatform.share.exception.*;
import com.docplatform.share.mapper.ShareMapper;
import com.docplatform.share.repository.ShareRepository;
import com.docplatform.share.service.ShareService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * Implémentation du service de gestion des partages.
 * 
 * Utilise les Feign Clients pour vérifier les documents et utilisateurs.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ShareServiceImpl implements ShareService {

    private final ShareRepository shareRepository;
    private final ShareMapper shareMapper;
    private final DocumentClient documentClient;
    private final UserClient userClient;

    @Override
    public ShareDTO createShare(UUID requesterId, CreateShareDTO createDTO) {
        log.info("Création de partage - Requester: {}, Document: {}, User: {}", 
                requesterId, createDTO.getDocumentId(), createDTO.getUtilisateurId());

        // RÈGLE 1: Vérifier que le document existe et récupérer le propriétaire
        DocumentDTO document = verifyDocumentExists(createDTO.getDocumentId());
        
        // RÈGLE 2: Vérifier que le requester est le propriétaire ou a les droits ADMIN
        if (!document.getProprietaireId().equals(requesterId)) {
            // Vérifier si le requester a les droits ADMIN sur ce document
            Optional<Share> requesterShare = shareRepository
                    .findByDocumentIdAndUtilisateurId(createDTO.getDocumentId(), requesterId);
            
            if (requesterShare.isEmpty() || !requesterShare.get().hasPermission(Permission.ADMIN)) {
                throw new UnauthorizedShareException(
                        "Vous n'avez pas les droits pour partager ce document");
            }
        }

        // RÈGLE 3: Vérifier que l'utilisateur cible existe
        verifyUserExists(createDTO.getUtilisateurId());

        // RÈGLE 4: Impossible de partager avec soi-même
        if (createDTO.getUtilisateurId().equals(document.getProprietaireId())) {
            throw new UnauthorizedShareException(
                    "Impossible de partager un document avec son propriétaire");
        }

        // RÈGLE 5: Vérifier si un partage existe déjà
        Optional<Share> existingShare = shareRepository
                .findByDocumentIdAndUtilisateurId(createDTO.getDocumentId(), createDTO.getUtilisateurId());

        if (existingShare.isPresent()) {
            // Mettre à jour les permissions du partage existant
            Share share = existingShare.get();
            share.setPermission(createDTO.getPermission());
            share.setMessage(createDTO.getMessage());
            share.setDateExpiration(createDTO.getDateExpiration());
            
            log.info("Partage existant mis à jour. ID: {}", share.getId());
            return shareMapper.toDTO(shareRepository.save(share));
        }

        // Créer le nouveau partage
        Share share = shareMapper.toEntity(createDTO);
        share.setProprietaireId(document.getProprietaireId());
        
        Share savedShare = shareRepository.save(share);
        log.info("Partage créé avec succès. ID: {}", savedShare.getId());

        return shareMapper.toDTO(savedShare);
    }

    @Override
    @Transactional(readOnly = true)
    public ShareDTO getShareById(UUID id) {
        Share share = shareRepository.findById(id)
                .orElseThrow(() -> new ShareNotFoundException(id));
        return shareMapper.toDTO(share);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ShareDTO> getSharesByDocument(UUID documentId, Pageable pageable) {
        return shareRepository.findByDocumentId(documentId, pageable)
                .map(shareMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ShareDTO> getSharesForUser(UUID userId, Pageable pageable) {
        return shareRepository.findActiveSharesByUtilisateurId(userId, pageable)
                .map(shareMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ShareDTO> getSharesByOwner(UUID ownerId, Pageable pageable) {
        return shareRepository.findByProprietaireId(ownerId, pageable)
                .map(shareMapper::toDTO);
    }

    @Override
    public ShareDTO updatePermission(UUID shareId, UUID requesterId, Permission newPermission) {
        log.info("Mise à jour permission - Share: {}, Requester: {}, New: {}", 
                shareId, requesterId, newPermission);

        Share share = shareRepository.findById(shareId)
                .orElseThrow(() -> new ShareNotFoundException(shareId));

        // Vérifier les droits du requester
        if (!share.getProprietaireId().equals(requesterId)) {
            throw new UnauthorizedShareException("Seul le propriétaire peut modifier les permissions");
        }

        share.setPermission(newPermission);
        return shareMapper.toDTO(shareRepository.save(share));
    }

    @Override
    public void deleteShare(UUID shareId, UUID requesterId) {
        log.info("Suppression partage - Share: {}, Requester: {}", shareId, requesterId);

        Share share = shareRepository.findById(shareId)
                .orElseThrow(() -> new ShareNotFoundException(shareId));

        // Le propriétaire ou l'utilisateur partagé peut supprimer
        if (!share.getProprietaireId().equals(requesterId) && 
            !share.getUtilisateurId().equals(requesterId)) {
            throw new UnauthorizedShareException("Vous ne pouvez pas supprimer ce partage");
        }

        shareRepository.delete(share);
        log.info("Partage supprimé. ID: {}", shareId);
    }

    @Override
    @Transactional(readOnly = true)
    public AccessCheckDTO checkAccess(UUID documentId, UUID userId, Permission requiredPermission) {
        log.debug("Vérification accès - Document: {}, User: {}, Required: {}", 
                documentId, userId, requiredPermission);

        // Vérifier si l'utilisateur est le propriétaire
        DocumentDTO document = documentClient.getDocument(documentId);
        if (document == null) {
            return AccessCheckDTO.denied("Document non trouvé ou service indisponible");
        }

        if (document.getProprietaireId().equals(userId)) {
            return AccessCheckDTO.granted(Permission.ADMIN, true);
        }

        // Vérifier les partages
        Optional<Share> share = shareRepository.findByDocumentIdAndUtilisateurId(documentId, userId);
        
        if (share.isEmpty()) {
            return AccessCheckDTO.denied("Aucun accès accordé à ce document");
        }

        Share s = share.get();
        
        if (s.isExpired()) {
            return AccessCheckDTO.denied("Le partage a expiré");
        }

        if (requiredPermission != null && !s.hasPermission(requiredPermission)) {
            return AccessCheckDTO.denied("Permission insuffisante. Requise: " + requiredPermission);
        }

        return AccessCheckDTO.granted(s.getPermission(), false);
    }

    @Override
    @Transactional(readOnly = true)
    public AccessCheckDTO checkAccess(UUID documentId, UUID userId) {
        return checkAccess(documentId, userId, null);
    }

    @Override
    public void revokeAllShares(UUID documentId, UUID requesterId) {
        log.warn("Révocation de tous les partages - Document: {}, Requester: {}", documentId, requesterId);

        DocumentDTO document = verifyDocumentExists(documentId);
        
        if (!document.getProprietaireId().equals(requesterId)) {
            throw new UnauthorizedShareException("Seul le propriétaire peut révoquer tous les partages");
        }

        shareRepository.deleteByDocumentId(documentId);
        log.info("Tous les partages révoqués pour le document: {}", documentId);
    }

    // ========== Méthodes utilitaires ==========

    private DocumentDTO verifyDocumentExists(UUID documentId) {
        DocumentDTO document = documentClient.getDocument(documentId);
        if (document == null) {
            throw new DocumentNotFoundException("Document non trouvé ou service indisponible: " + documentId);
        }
        return document;
    }

    private void verifyUserExists(UUID userId) {
        UserDTO user = userClient.getUser(userId);
        if (user == null) {
            throw new UserNotFoundException("Utilisateur non trouvé ou service indisponible: " + userId);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ShareDTO> getAllShares(Pageable pageable) {
        log.debug("Récupération de tous les partages (admin)");
        return shareRepository.findAll(pageable)
                .map(shareMapper::toDTO);
    }
}
