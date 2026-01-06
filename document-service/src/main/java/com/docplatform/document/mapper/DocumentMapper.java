package com.docplatform.document.mapper;

import com.docplatform.document.dto.CreateDocumentDTO;
import com.docplatform.document.dto.DocumentDTO;
import com.docplatform.document.dto.UpdateDocumentDTO;
import com.docplatform.document.entity.Document;
import org.mapstruct.*;

import java.util.List;

/**
 * Mapper MapStruct pour la conversion Document <-> DTO.
 */
@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface DocumentMapper {

    /**
     * Convertit une entité Document en DTO.
     */
    DocumentDTO toDTO(Document document);

    /**
     * Convertit une liste d'entités en liste de DTOs.
     */
    List<DocumentDTO> toDTOList(List<Document> documents);

    /**
     * Convertit un DTO de création en entité.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "statut", ignore = true)
    @Mapping(target = "cheminFichier", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    Document toEntity(CreateDocumentDTO createDTO);

    /**
     * Met à jour une entité existante avec les données du DTO.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "proprietaireId", ignore = true)
    @Mapping(target = "cheminFichier", ignore = true)
    @Mapping(target = "taille", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    void updateEntityFromDTO(UpdateDocumentDTO updateDTO, @MappingTarget Document document);
}
