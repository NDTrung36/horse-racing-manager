package com.horseracing.backend.mapper;

import com.horseracing.backend.dto.app.BreederResponseDto;
import com.horseracing.backend.dto.app.BreederSaveRequestDto;
import com.horseracing.backend.entity.Breeder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring") // tự gen BreederMapperImpl và Spring sẽ tự inject
public interface BreederMapper {

    Breeder toEntity(BreederSaveRequestDto dto); // DTO -> Entity

    BreederResponseDto toAppResponseDto(Breeder entity); // Entity -> DTO

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)

    void updateEntityFromDto(
            @MappingTarget Breeder entity,
            BreederSaveRequestDto dto);
    //@MappingTarget: KHÔNG tạo object mới mà sửa trực tiếp object đang có - cập nhật trực tiếp
}
