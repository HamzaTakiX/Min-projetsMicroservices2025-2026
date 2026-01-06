package com.docplatform.document.controller;

import com.docplatform.document.dto.CreateDocumentDTO;
import com.docplatform.document.dto.DocumentDTO;
import com.docplatform.document.dto.UpdateDocumentDTO;
import com.docplatform.document.service.DocumentService;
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

import java.util.UUID;

/**
 * Contrôleur REST pour la gestion des documents.
 */
@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Documents", description = "API de gestion des documents")
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping
    @Operation(summary = "Créer un document", description = "Crée un nouveau document dans le système")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Document créé avec succès",
                content = @Content(schema = @Schema(implementation = DocumentDTO.class))),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    public ResponseEntity<DocumentDTO> createDocument(
            @Valid @RequestBody CreateDocumentDTO createDTO) {
        log.info("Requête de création de document: {}", createDTO.getTitre());
        DocumentDTO createdDocument = documentService.createDocument(createDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdDocument);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un document", description = "Récupère un document par son identifiant")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Document trouvé",
                content = @Content(schema = @Schema(implementation = DocumentDTO.class))),
        @ApiResponse(responseCode = "404", description = "Document non trouvé")
    })
    public ResponseEntity<DocumentDTO> getDocument(
            @Parameter(description = "ID du document") @PathVariable UUID id) {
        log.debug("Requête de récupération du document: {}", id);
        DocumentDTO document = documentService.getDocumentById(id);
        return ResponseEntity.ok(document);
    }

    @GetMapping
    @Operation(summary = "Lister les documents", description = "Récupère tous les documents avec pagination")
    @ApiResponse(responseCode = "200", description = "Liste des documents")
    public ResponseEntity<Page<DocumentDTO>> getAllDocuments(
            @PageableDefault(size = 20, sort = "dateCreation") Pageable pageable) {
        log.debug("Requête de liste des documents - Page: {}", pageable.getPageNumber());
        Page<DocumentDTO> documents = documentService.getAllDocuments(pageable);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/proprietaire/{proprietaireId}")
    @Operation(summary = "Lister les documents d'un utilisateur", 
               description = "Récupère tous les documents d'un propriétaire spécifique")
    @ApiResponse(responseCode = "200", description = "Liste des documents du propriétaire")
    public ResponseEntity<Page<DocumentDTO>> getDocumentsByProprietaire(
            @Parameter(description = "ID du propriétaire") @PathVariable UUID proprietaireId,
            @PageableDefault(size = 20, sort = "dateCreation") Pageable pageable) {
        log.debug("Requête de liste des documents du propriétaire: {}", proprietaireId);
        Page<DocumentDTO> documents = documentService.getDocumentsByProprietaire(proprietaireId, pageable);
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/search")
    @Operation(summary = "Rechercher des documents", description = "Recherche des documents par titre")
    @ApiResponse(responseCode = "200", description = "Résultats de la recherche")
    public ResponseEntity<Page<DocumentDTO>> searchDocuments(
            @Parameter(description = "Terme de recherche") @RequestParam String titre,
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Requête de recherche de documents: {}", titre);
        Page<DocumentDTO> documents = documentService.searchByTitre(titre, pageable);
        return ResponseEntity.ok(documents);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un document", description = "Met à jour les informations d'un document")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Document mis à jour",
                content = @Content(schema = @Schema(implementation = DocumentDTO.class))),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "404", description = "Document non trouvé")
    })
    public ResponseEntity<DocumentDTO> updateDocument(
            @Parameter(description = "ID du document") @PathVariable UUID id,
            @Valid @RequestBody UpdateDocumentDTO updateDTO) {
        log.info("Requête de mise à jour du document: {}", id);
        DocumentDTO updatedDocument = documentService.updateDocument(id, updateDTO);
        return ResponseEntity.ok(updatedDocument);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un document", description = "Supprime un document (soft delete)")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Document supprimé"),
        @ApiResponse(responseCode = "404", description = "Document non trouvé")
    })
    public ResponseEntity<Void> deleteDocument(
            @Parameter(description = "ID du document") @PathVariable UUID id) {
        log.info("Requête de suppression du document: {}", id);
        documentService.deleteDocument(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/hard")
    @Operation(summary = "Supprimer définitivement", description = "Supprime définitivement un document")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Document supprimé définitivement"),
        @ApiResponse(responseCode = "404", description = "Document non trouvé")
    })
    public ResponseEntity<Void> hardDeleteDocument(
            @Parameter(description = "ID du document") @PathVariable UUID id) {
        log.warn("Requête de suppression définitive du document: {}", id);
        documentService.hardDeleteDocument(id);
        return ResponseEntity.noContent().build();
    }
}
