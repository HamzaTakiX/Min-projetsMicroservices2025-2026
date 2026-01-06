package com.docplatform.share.repository;

import com.docplatform.share.entity.Share;
import com.docplatform.share.entity.Share.Permission;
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
 * Repository JPA pour l'entité Share.
 */
@Repository
public interface ShareRepository extends JpaRepository<Share, UUID> {

    /**
     * Trouve un partage par document et utilisateur.
     */
    Optional<Share> findByDocumentIdAndUtilisateurId(UUID documentId, UUID utilisateurId);

    /**
     * Vérifie si un partage existe.
     */
    boolean existsByDocumentIdAndUtilisateurId(UUID documentId, UUID utilisateurId);

    /**
     * Trouve tous les partages d'un document.
     */
    List<Share> findByDocumentId(UUID documentId);

    /**
     * Trouve tous les partages d'un document avec pagination.
     */
    Page<Share> findByDocumentId(UUID documentId, Pageable pageable);

    /**
     * Trouve tous les documents partagés avec un utilisateur.
     */
    Page<Share> findByUtilisateurId(UUID utilisateurId, Pageable pageable);

    /**
     * Trouve tous les partages créés par un propriétaire.
     */
    Page<Share> findByProprietaireId(UUID proprietaireId, Pageable pageable);

    /**
     * Trouve les partages non expirés d'un utilisateur.
     */
    @Query("SELECT s FROM Share s WHERE s.utilisateurId = :userId " +
           "AND (s.dateExpiration IS NULL OR s.dateExpiration > CURRENT_TIMESTAMP)")
    Page<Share> findActiveSharesByUtilisateurId(@Param("userId") UUID userId, Pageable pageable);

    /**
     * Vérifie si un utilisateur a accès à un document avec une permission minimale.
     */
    @Query("SELECT COUNT(s) > 0 FROM Share s WHERE s.documentId = :docId AND s.utilisateurId = :userId " +
           "AND (s.dateExpiration IS NULL OR s.dateExpiration > CURRENT_TIMESTAMP)")
    boolean hasAccess(@Param("docId") UUID documentId, @Param("userId") UUID userId);

    /**
     * Supprime tous les partages d'un document.
     */
    void deleteByDocumentId(UUID documentId);

    /**
     * Compte les partages d'un document.
     */
    long countByDocumentId(UUID documentId);
}
