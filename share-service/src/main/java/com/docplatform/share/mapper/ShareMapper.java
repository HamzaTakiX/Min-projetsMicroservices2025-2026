package com.docplatform.share.mapper;

import com.docplatform.share.dto.CreateShareDTO;
import com.docplatform.share.dto.ShareDTO;
import com.docplatform.share.entity.Share;
import org.mapstruct.*;

import java.util.List;

/**
 * Mapper MapStruct pour la conversion Share <-> DTO.
 */
@Mapper(componentModel = "spring")
public interface ShareMapper {

    ShareDTO toDTO(Share share);

    List<ShareDTO> toDTOList(List<Share> shares);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "proprietaireId", ignore = true)
    @Mapping(target = "notifie", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    Share toEntity(CreateShareDTO createDTO);
}
