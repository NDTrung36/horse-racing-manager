// com/horseracing/backend/mapper/SummaryMapper.java
package com.horseracing.backend.mapper;

import com.horseracing.backend.dto.web.SummaryRankDto;
import com.horseracing.backend.dto.web.SummaryResultYearDto;
import com.horseracing.backend.entity.SummaryRank;
import com.horseracing.backend.entity.SummaryResultYear;
import org.mapstruct.Mapper;

/**
 * MapStruct mapper cho SummaryResultYear và SummaryRank.
 * Tất cả fields đều khớp tên → không cần @Mapping bổ sung.
 */
@Mapper(componentModel = "spring")
public interface SummaryMapper {

    SummaryResultYearDto toDto(SummaryResultYear entity);

    SummaryRankDto toDto(SummaryRank entity);
}
