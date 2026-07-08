package com.horseracing.backend.mapper;

import com.horseracing.backend.dto.app.TrainerResponseDto;
import com.horseracing.backend.dto.app.TrainerSaveRequestDto;
import com.horseracing.backend.entity.Trainer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TrainerMapper {

    Trainer toEntity(TrainerSaveRequestDto dto);

    TrainerResponseDto toAppResponseDto(Trainer entity);

    com.horseracing.backend.dto.web.TrainerResponseDto toWebResponseDto(Trainer entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntityFromDto(@MappingTarget Trainer entity, TrainerSaveRequestDto dto);
}
