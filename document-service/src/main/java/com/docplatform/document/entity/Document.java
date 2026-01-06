package com.docplatform.document.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entité Document - Représente un document dans le système.
 */
@Entity
@Table(name = "documents", indexes = {
    @Index(name = "idx_document_proprietaire", columnList = "proprietaire_id"),
    @Index(name = "idx_document_titre", columnList = "titre")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "titre", nullable = false, length = 255)
    private String titre;

    @Column(name = "contenu", columnDefinition = "TEXT")
    private String contenu;

    @Column(name = "proprietaire_id", nullable = false)
    private UUID proprietaireId;

    @Column(name = "type_mime", length = 100)
    private String typeMime;

    @Column(name = "taille")
    private Long taille;

    @Column(name = "chemin_fichier", length = 500)
    private String cheminFichier;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", length = 20)
    @Builder.Default
    private DocumentStatut statut = DocumentStatut.ACTIF;

    @Version
    private Long version;

    @CreationTimestamp
    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation;

    @UpdateTimestamp
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    /**
     * Statut possible d'un document
     */
    public enum DocumentStatut {
        ACTIF,
        ARCHIVE,
        SUPPRIME
    }
}
