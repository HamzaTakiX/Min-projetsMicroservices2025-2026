package com.docplatform.user.mapper;

import com.docplatform.user.dto.CreateUserDTO;
import com.docplatform.user.dto.UpdateUserDTO;
import com.docplatform.user.dto.UserDTO;
import com.docplatform.user.entity.User;
import org.mapstruct.*;

import java.util.List;

/**
 * Mapper MapStruct pour la conversion User <-> DTO.
 */
@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface UserMapper {

    /**
     * Convertit une entité User en DTO.
     */
    UserDTO toDTO(User user);

    /**
     * Convertit une liste d'entités en liste de DTOs.
     */
    List<UserDTO> toDTOList(List<User> users);

    /**
     * Convertit un DTO de création en entité.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "statut", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "avatarUrl", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    User toEntity(CreateUserDTO createDTO);

    /**
     * Met à jour une entité existante avec les données du DTO.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    void updateEntityFromDTO(UpdateUserDTO updateDTO, @MappingTarget User user);
}
