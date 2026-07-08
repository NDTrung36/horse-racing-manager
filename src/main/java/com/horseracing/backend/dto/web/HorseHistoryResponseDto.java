package com.horseracing.backend.dto.web;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HorseHistoryResponseDto {

    private String horseId;
    private String horseName;
    private Integer totalRuns;
    private Integer firstPlaces;
    private Integer secondPlaces;
    private Integer thirdPlaces;
    private Double totalEarnings;
    private List<HorseHistoryRecordDto> historyRecords;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class HorseHistoryRecordDto {
        private String raceId;
        private String raceName;
        private LocalDate raceDate;
        private Integer resultNumber;
        private Integer horseNumber;
        private String jockeyId;
        private String jockeyName;
        private Float weight;
        private Float resultTime;
        private String prizeMoney;
    }
}
