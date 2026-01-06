package com.docplatform.share.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entité Share - Représente un partage de document avec un utilisateur.
 */
@Entity
@Table(name = "shares", 
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_document_user", columnNames = {"document_id", "utilisateur_id"})
    },
    indexes = {
        @Index(name = "idx_share_document", columnList = "document_id"),
        @Index(name = "idx_share_user", columnList = "utilisateur_id")
    })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Share {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "document_id", nullable = false)
    private UUID documentId;

    @Column(name = "utilisateur_id", nullable = false)
    private UUID utilisateurId;

    @Column(name = "proprietaire_id", nullable = false)
    private UUID proprietaireId;

    @Enumerated(EnumType.STRING)
    @Column(name = "permission", nullable = false, length = 20)
    private Permission permission;

    @Column(name = "message", length = 500)
    private String message;

    @Column(name = "date_expiration")
    private LocalDateTime dateExpiration;

    @Column(name = "notifie")
    @Builder.Default
    private Boolean notifie = false;

    @Version
    private Long version;

    @CreationTimestamp
    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation;

    @UpdateTimestamp
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    /**
     * Permissions possibles sur un document partagé
     */
    public enum Permission {
        READ,   // Lecture seule
        WRITE,  // Lecture et modification
        ADMIN   // Contrôle total (peut repartager)
    }

    /**
     * Vérifie si le partage est expiré
     */
    public boolean isExpired() {
        return dateExpiration != null && LocalDateTime.now().isAfter(dateExpiration);
    }

    /**
     * Vérifie si l'utilisateur a au moins la permission spécifiée
     */
    public boolean hasPermission(Permission requiredPermission) {
        if (isExpired()) return false;
        return this.permission.ordinal() >= requiredPermission.ordinal();
    }
}
