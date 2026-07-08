package com.horseracing.backend.mapper;

import com.horseracing.backend.dto.app.RaceResponseDto;
import com.horseracing.backend.dto.app.RaceSaveRequestDto;
import com.horseracing.backend.entity.Race;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface RaceMapper {

    Race toEntity(RaceSaveRequestDto dto);

    RaceResponseDto toAppResponseDto(Race entity);

    com.horseracing.backend.dto.web.RaceResponseDto toWebResponseDto(Race entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntityFromDto(@MappingTarget Race entity, RaceSaveRequestDto dto);
}
