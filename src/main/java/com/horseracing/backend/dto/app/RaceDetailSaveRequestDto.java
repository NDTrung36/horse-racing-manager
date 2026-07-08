package com.horseracing.backend.dto.app;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RaceDetailSaveRequestDto {

    private Integer areaType;

    @NotBlank(message = "Race ID must not be blank")
    private String raceId;

    private Long tableRaceId;

    private Integer resultNumber;

    private Integer waku;

    private Integer horseNumber;

    @NotBlank(message = "Horse ID must not be blank")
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
}
