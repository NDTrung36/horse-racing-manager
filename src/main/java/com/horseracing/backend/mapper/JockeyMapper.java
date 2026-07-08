package com.horseracing.backend.mapper;

import com.horseracing.backend.dto.app.JockeyResponseDto;
import com.horseracing.backend.dto.app.JockeySaveRequestDto;
import com.horseracing.backend.entity.Jockey;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface JockeyMapper {

    Jockey toEntity(JockeySaveRequestDto dto);

    JockeyResponseDto toAppResponseDto(Jockey entity);

    com.horseracing.backend.dto.web.JockeyResponseDto toWebResponseDto(Jockey entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntityFromDto(@MappingTarget Jockey entity, JockeySaveRequestDto dto);
}
