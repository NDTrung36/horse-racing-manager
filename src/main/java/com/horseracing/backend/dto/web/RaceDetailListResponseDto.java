package com.horseracing.backend.dto.web;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RaceDetailListResponseDto {

    private String raceId;
    private List<RaceDetailDto> raceDetails;
    private Long totalElements;
    private Integer totalPages;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RaceDetailDto {
        // TODO xác nhận có cần expose không
        private Long id;

        private Integer areaType;

        private Long tableRaceId;

        private Integer resultNumber;

        private Integer waku;

        private Integer horseNumber;

        private String horseId;

        private String horseName;

        private Integer horseSex;

        private Float weight;

        private String jockeyId;

        private String jockeyName;

        private Float resultTime;

        private String resultDiffTime;

        private Integer horsePopularity;

        private Float winRate;

        private Float back3f;

        private Integer corner;

        private String cornerInfo;

        private String trainerId;

        private String trainerName;

        private Integer horseWeight;

        private Integer horseWeightChange;

        private String prizeMoney;

        private Integer passingOrder;
    }
}
