package com.horseracing.backend.mapper;

import com.horseracing.backend.dto.app.RaceDetailResponseDto;
import com.horseracing.backend.dto.app.RaceDetailSaveRequestDto;
import com.horseracing.backend.entity.RaceDetail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface RaceDetailMapper {

    RaceDetail toEntity(RaceDetailSaveRequestDto dto);

    RaceDetailResponseDto toAppResponseDto(RaceDetail entity);

    com.horseracing.backend.dto.web.RaceDetailListResponseDto.RaceDetailDto toWebResponseDto(RaceDetail entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntityFromDto(@MappingTarget RaceDetail entity, RaceDetailSaveRequestDto dto);
}
