package com.horseracing.backend.mapper;

import com.horseracing.backend.dto.app.BreederResponseDto;
import com.horseracing.backend.dto.app.BreederSaveRequestDto;
import com.horseracing.backend.entity.Breeder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface BreederMapper {

    Breeder toEntity(BreederSaveRequestDto dto);

    BreederResponseDto toAppResponseDto(Breeder entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntityFromDto(@MappingTarget Breeder entity, BreederSaveRequestDto dto);
}
