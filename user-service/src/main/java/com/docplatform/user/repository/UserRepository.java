package com.docplatform.user.repository;

import com.docplatform.user.entity.User;
import com.docplatform.user.entity.User.UserStatut;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository JPA pour l'entité User.
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Trouve un utilisateur par son email.
     */
    Optional<User> findByEmail(String email);

    /**
     * Vérifie si un email existe déjà.
     */
    boolean existsByEmail(String email);

    /**
     * Vérifie si un email existe pour un autre utilisateur.
     */
    @Query("SELECT COUNT(u) > 0 FROM User u WHERE u.email = :email AND u.id != :userId")
    boolean existsByEmailAndIdNot(@Param("email") String email, @Param("userId") UUID userId);

    /**
     * Trouve tous les utilisateurs par statut.
     */
    Page<User> findByStatut(UserStatut statut, Pageable pageable);

    /**
     * Recherche par nom ou prénom.
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.nom) LIKE LOWER(CONCAT('%', :search, '%')) OR LOWER(u.prenom) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<User> searchByNomOrPrenom(@Param("search") String search, Pageable pageable);

    /**
     * Trouve un utilisateur actif par ID.
     */
    Optional<User> findByIdAndStatutNot(UUID id, UserStatut statut);

    /**
     * Compte les utilisateurs actifs.
     */
    long countByStatut(UserStatut statut);
}
