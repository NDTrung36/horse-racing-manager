// com/horseracing/backend/dto/web/SummaryResultYearDto.java
package com.horseracing.backend.dto.web;

import lombok.*;

import java.time.LocalDateTime;

/**
 * DTO response cho SummaryResultYear — thống kê kết quả đua theo năm của 1 thực thể.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SummaryResultYearDto {

    private Long id;
    private String defineId;
    /** 1=horse, 2=jockey, 3=trainer, 4=owner */
    private Integer defineType;
    private Integer yearNum;
    /** 0=trung ương, 1=địa phương */
    private Integer areaType;
    private Integer result1st;
    private Integer result2nd;
    private Integer result3rd;
    private Integer resultOther;
    private Integer totalTimeRace;
    private Integer rankOfYear;
    private Integer rankSameYear;
    private Integer gradedWins;
    private Integer gradedStats;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
