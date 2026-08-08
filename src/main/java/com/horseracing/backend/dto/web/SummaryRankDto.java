// com/horseracing/backend/dto/web/SummaryRankDto.java
package com.horseracing.backend.dto.web;

import lombok.*;

/**
 * DTO response cho SummaryRank — tổng hợp win/top3 theo loại entity.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SummaryRankDto {

    private Long id;
    /** "horse", "jockey", "trainer", "owner" */
    private String type;
    /** Tổng số lần về nhất (all-time, all-area) */
    private Long winCount;
    /** Tổng số lần top 3 (nhất + nhì + ba) */
    private Long thirdCount;
}
