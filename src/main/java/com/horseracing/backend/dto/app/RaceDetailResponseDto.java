package com.horseracing.backend.dto.app;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RaceDetailResponseDto {

    // TODO xác nhận có cần expose không
    private Long id;

    private Integer areaType;

    private String raceId;

    private Long tableRaceId;

    private Integer resultNumber;

    private Integer waku;

    private Integer horseNumber;

    private String horseId;

    private Integer horseSex;

    private Float weight;

    private String jockeyId;

    private Float resultTime;

    private String resultDiffTime;

    private Integer horsePopularity;

    private Float winRate;

    private Float back3f;

    private Integer corner;

    private String cornerInfo;

    private String trainerId;

    private Integer horseWeight;

    private Integer horseWeightChange;

    private String prizeMoney;

    private Integer passingOrder;

    private LocalDateTime createdAt;
}
