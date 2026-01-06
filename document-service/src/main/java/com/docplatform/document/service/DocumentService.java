package com.docplatform.document.service;

import com.docplatform.document.dto.CreateDocumentDTO;
import com.docplatform.document.dto.DocumentDTO;
import com.docplatform.document.dto.UpdateDocumentDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * Interface du service de gestion des documents.
 */
public interface DocumentService {

    /**
     * Crée un nouveau document.
     */
    DocumentDTO createDocument(CreateDocumentDTO createDTO);

    /**
     * Récupère un document par son ID.
     */
    DocumentDTO getDocumentById(UUID id);

    /**
     * Récupère tous les documents avec pagination.
     */
    Page<DocumentDTO> getAllDocuments(Pageable pageable);

    /**
     * Récupère tous les documents d'un propriétaire.
     */
    Page<DocumentDTO> getDocumentsByProprietaire(UUID proprietaireId, Pageable pageable);

    /**
     * Met à jour un document existant.
     */
    DocumentDTO updateDocument(UUID id, UpdateDocumentDTO updateDTO);

    /**
     * Supprime un document (soft delete).
     */
    void deleteDocument(UUID id);

    /**
     * Supprime définitivement un document.
     */
    void hardDeleteDocument(UUID id);

    /**
     * Recherche des documents par titre.
     */
    Page<DocumentDTO> searchByTitre(String titre, Pageable pageable);

    /**
     * Vérifie si un document appartient à un utilisateur.
     */
    boolean isOwner(UUID documentId, UUID userId);
}
