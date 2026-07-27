package com.horseracing.backend.mapper;

import com.horseracing.backend.dto.app.HorseResponseDto;
import com.horseracing.backend.dto.app.HorseSaveRequestDto;
import com.horseracing.backend.entity.Horse;
import com.horseracing.backend.entity.enums.HorseSex;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface HorseMapper {

    Horse toEntity(HorseSaveRequestDto dto);

    HorseResponseDto toAppResponseDto(Horse entity);

    com.horseracing.backend.dto.web.HorseResponseDto toWebResponseDto(Horse entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntityFromDto(@MappingTarget Horse entity, HorseSaveRequestDto dto);

    default Integer map(HorseSex sex) {
        return sex != null ? sex.getCode() : null;
    }

    default HorseSex map(Integer code) {
        return HorseSex.fromCode(code);
    }
}

