package com.docplatform.document.service.impl;

import com.docplatform.document.client.ShareClient;
import com.docplatform.document.dto.CreateDocumentDTO;
import com.docplatform.document.dto.DocumentDTO;
import com.docplatform.document.dto.UpdateDocumentDTO;
import com.docplatform.document.entity.Document;
import com.docplatform.document.entity.Document.DocumentStatut;
import com.docplatform.document.exception.DocumentNotFoundException;
import com.docplatform.document.mapper.DocumentMapper;
import com.docplatform.document.repository.DocumentRepository;
import com.docplatform.document.service.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Implémentation du service de gestion des documents.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentMapper documentMapper;
    private final ShareClient shareClient;

    @Override
    public DocumentDTO createDocument(CreateDocumentDTO createDTO) {
        log.info("Création d'un nouveau document: {}", createDTO.getTitre());
        
        Document document = documentMapper.toEntity(createDTO);
        document.setStatut(DocumentStatut.ACTIF);
        
        Document savedDocument = documentRepository.save(document);
        log.info("Document créé avec succès. ID: {}", savedDocument.getId());
        
        return documentMapper.toDTO(savedDocument);
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentDTO getDocumentById(UUID id) {
        log.debug("Recherche du document ID: {}", id);
        
        Document document = findDocumentOrThrow(id);
        return documentMapper.toDTO(document);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> getAllDocuments(Pageable pageable) {
        log.debug("Récupération de tous les documents - Page: {}", pageable.getPageNumber());
        
        return documentRepository.findByStatutNot(DocumentStatut.SUPPRIME, pageable)
                .map(documentMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> getDocumentsByProprietaire(UUID proprietaireId, Pageable pageable) {
        log.debug("Récupération des documents du propriétaire: {}", proprietaireId);
        
        return documentRepository.findByProprietaireIdAndStatut(proprietaireId, DocumentStatut.ACTIF, pageable)
                .map(documentMapper::toDTO);
    }

    @Override
    public DocumentDTO updateDocument(UUID id, UpdateDocumentDTO updateDTO) {
        log.info("Mise à jour du document ID: {}", id);
        
        Document document = findDocumentOrThrow(id);
        documentMapper.updateEntityFromDTO(updateDTO, document);
        
        Document updatedDocument = documentRepository.save(document);
        log.info("Document mis à jour avec succès. ID: {}", id);
        
        return documentMapper.toDTO(updatedDocument);
    }

    @Override
    public void deleteDocument(UUID id) {
        log.info("Suppression logique du document ID: {}", id);
        
        Document document = findDocumentOrThrow(id);
        
        // Révoquer tous les partages de ce document
        try {
            log.debug("Révocation de tous les partages pour le document: {}", id);
            shareClient.revokeAllShares(id, document.getProprietaireId());
            log.info("Partages révoqués avec succès pour le document: {}", id);
        } catch (Exception e) {
            log.warn("Erreur lors de la révocation des partages pour le document {}: {}", id, e.getMessage());
            // Continue with document deletion even if share revocation fails
        }
        
        document.setStatut(DocumentStatut.SUPPRIME);
        documentRepository.save(document);
        
        log.info("Document marqué comme supprimé. ID: {}", id);
    }

    @Override
    public void hardDeleteDocument(UUID id) {
        log.warn("Suppression définitive du document ID: {}", id);
        
        if (!documentRepository.existsById(id)) {
            throw new DocumentNotFoundException(id);
        }
        
        documentRepository.deleteById(id);
        log.info("Document supprimé définitivement. ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentDTO> searchByTitre(String titre, Pageable pageable) {
        log.debug("Recherche de documents par titre: {}", titre);
        
        return documentRepository.searchByTitre(titre, pageable)
                .map(documentMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isOwner(UUID documentId, UUID userId) {
        return documentRepository.existsByIdAndProprietaireId(documentId, userId);
    }

    /**
     * Recherche un document ou lève une exception.
     */
    private Document findDocumentOrThrow(UUID id) {
        return documentRepository.findByIdAndStatutNot(id, DocumentStatut.SUPPRIME)
                .orElseThrow(() -> new DocumentNotFoundException(id));
    }
}
