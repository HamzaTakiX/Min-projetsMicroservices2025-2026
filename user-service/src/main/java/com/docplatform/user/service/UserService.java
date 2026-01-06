package com.docplatform.user.service;

import com.docplatform.user.dto.CreateUserDTO;
import com.docplatform.user.dto.UpdateUserDTO;
import com.docplatform.user.dto.UserDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

/**
 * Interface du service de gestion des utilisateurs.
 */
public interface UserService {

    /**
     * Crée un nouvel utilisateur.
     */
    UserDTO createUser(CreateUserDTO createDTO);

    /**
     * Récupère un utilisateur par son ID.
     */
    UserDTO getUserById(UUID id);

    /**
     * Récupère un utilisateur par son email.
     */
    UserDTO getUserByEmail(String email);

    /**
     * Récupère tous les utilisateurs avec pagination.
     */
    Page<UserDTO> getAllUsers(Pageable pageable);

    /**
     * Met à jour un utilisateur existant.
     */
    UserDTO updateUser(UUID id, UpdateUserDTO updateDTO);

    /**
     * Désactive un utilisateur.
     */
    void deactivateUser(UUID id);

    /**
     * Supprime définitivement un utilisateur.
     */
    void deleteUser(UUID id);

    /**
     * Recherche des utilisateurs par nom ou prénom.
     */
    Page<UserDTO> searchUsers(String search, Pageable pageable);

    /**
     * Vérifie si un email est disponible.
     */
    boolean isEmailAvailable(String email);
}
