package com.docplatform.document.repository;

import com.docplatform.document.entity.Document;
import com.docplatform.document.entity.Document.DocumentStatut;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository JPA pour l'entité Document.
 */
@Repository
public interface DocumentRepository extends JpaRepository<Document, UUID> {

    /**
     * Trouve tous les documents d'un propriétaire.
     */
    List<Document> findByProprietaireId(UUID proprietaireId);

    /**
     * Trouve tous les documents d'un propriétaire avec pagination.
     */
    Page<Document> findByProprietaireId(UUID proprietaireId, Pageable pageable);

    /**
     * Trouve tous les documents par statut.
     */
    List<Document> findByStatut(DocumentStatut statut);

    /**
     * Trouve tous les documents excluant un statut.
     */
    Page<Document> findByStatutNot(DocumentStatut statut, Pageable pageable);

    /**
     * Trouve tous les documents d'un propriétaire par statut.
     */
    Page<Document> findByProprietaireIdAndStatut(UUID proprietaireId, DocumentStatut statut, Pageable pageable);

    /**
     * Recherche de documents par titre (insensible à la casse).
     */
    @Query("SELECT d FROM Document d WHERE LOWER(d.titre) LIKE LOWER(CONCAT('%', :titre, '%'))")
    Page<Document> searchByTitre(@Param("titre") String titre, Pageable pageable);

    /**
     * Recherche de documents d'un propriétaire par titre.
     */
    @Query("SELECT d FROM Document d WHERE d.proprietaireId = :proprietaireId AND LOWER(d.titre) LIKE LOWER(CONCAT('%', :titre, '%'))")
    Page<Document> searchByProprietaireIdAndTitre(
            @Param("proprietaireId") UUID proprietaireId,
            @Param("titre") String titre,
            Pageable pageable);

    /**
     * Vérifie si un document appartient à un utilisateur.
     */
    boolean existsByIdAndProprietaireId(UUID id, UUID proprietaireId);

    /**
     * Compte le nombre de documents d'un propriétaire.
     */
    long countByProprietaireId(UUID proprietaireId);

    /**
     * Trouve un document par ID excluant les supprimés.
     */
    Optional<Document> findByIdAndStatutNot(UUID id, DocumentStatut statut);
}
