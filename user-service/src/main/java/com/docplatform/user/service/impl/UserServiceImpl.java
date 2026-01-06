package com.docplatform.user.service.impl;

import com.docplatform.user.dto.CreateUserDTO;
import com.docplatform.user.dto.UpdateUserDTO;
import com.docplatform.user.dto.UserDTO;
import com.docplatform.user.entity.User;
import com.docplatform.user.entity.User.UserStatut;
import com.docplatform.user.exception.EmailAlreadyExistsException;
import com.docplatform.user.exception.UserNotFoundException;
import com.docplatform.user.mapper.UserMapper;
import com.docplatform.user.repository.UserRepository;
import com.docplatform.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Implémentation du service de gestion des utilisateurs.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    public UserDTO createUser(CreateUserDTO createDTO) {
        log.info("Création d'un nouvel utilisateur: {}", createDTO.getEmail());

        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(createDTO.getEmail())) {
            log.warn("Email déjà utilisé: {}", createDTO.getEmail());
            throw new EmailAlreadyExistsException(createDTO.getEmail());
        }

        User user = userMapper.toEntity(createDTO);
        user.setStatut(UserStatut.ACTIF);

        User savedUser = userRepository.save(user);
        log.info("Utilisateur créé avec succès. ID: {}", savedUser.getId());

        return userMapper.toDTO(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO getUserById(UUID id) {
        log.debug("Recherche de l'utilisateur ID: {}", id);
        User user = findUserOrThrow(id);
        return userMapper.toDTO(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDTO getUserByEmail(String email) {
        log.debug("Recherche de l'utilisateur par email: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("Utilisateur non trouvé avec l'email: " + email));
        return userMapper.toDTO(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDTO> getAllUsers(Pageable pageable) {
        log.debug("Récupération de tous les utilisateurs - Page: {}", pageable.getPageNumber());
        return userRepository.findByStatut(UserStatut.ACTIF, pageable)
                .map(userMapper::toDTO);
    }

    @Override
    public UserDTO updateUser(UUID id, UpdateUserDTO updateDTO) {
        log.info("Mise à jour de l'utilisateur ID: {}", id);

        User user = findUserOrThrow(id);

        // Vérifier si le nouvel email est déjà utilisé par un autre utilisateur
        if (updateDTO.getEmail() != null && !updateDTO.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmailAndIdNot(updateDTO.getEmail(), id)) {
                log.warn("Email déjà utilisé par un autre compte: {}", updateDTO.getEmail());
                throw new EmailAlreadyExistsException(updateDTO.getEmail());
            }
        }

        userMapper.updateEntityFromDTO(updateDTO, user);
        User updatedUser = userRepository.save(user);
        log.info("Utilisateur mis à jour avec succès. ID: {}", id);

        return userMapper.toDTO(updatedUser);
    }

    @Override
    public void deactivateUser(UUID id) {
        log.info("Désactivation de l'utilisateur ID: {}", id);
        User user = findUserOrThrow(id);
        user.setStatut(UserStatut.INACTIF);
        userRepository.save(user);
        log.info("Utilisateur désactivé. ID: {}", id);
    }

    @Override
    public void deleteUser(UUID id) {
        log.warn("Suppression définitive de l'utilisateur ID: {}", id);
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        userRepository.deleteById(id);
        log.info("Utilisateur supprimé définitivement. ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserDTO> searchUsers(String search, Pageable pageable) {
        log.debug("Recherche d'utilisateurs: {}", search);
        return userRepository.searchByNomOrPrenom(search, pageable)
                .map(userMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }

    private User findUserOrThrow(UUID id) {
        return userRepository.findByIdAndStatutNot(id, UserStatut.SUSPENDU)
                .orElseThrow(() -> new UserNotFoundException(id));
    }
}
