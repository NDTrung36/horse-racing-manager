package com.horseracing.backend.mapper;

import com.horseracing.backend.dto.app.OwnerResponseDto;
import com.horseracing.backend.dto.app.OwnerSaveRequestDto;
import com.horseracing.backend.entity.Owner;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface OwnerMapper {

    Owner toEntity(OwnerSaveRequestDto dto);

    OwnerResponseDto toAppResponseDto(Owner entity);

    com.horseracing.backend.dto.web.OwnerResponseDto toWebResponseDto(Owner entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntityFromDto(@MappingTarget Owner entity, OwnerSaveRequestDto dto);
}
