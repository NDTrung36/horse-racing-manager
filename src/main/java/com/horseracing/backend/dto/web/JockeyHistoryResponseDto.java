package com.horseracing.backend.dto.web;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JockeyHistoryResponseDto {

    private String jockeyId;
    private String jockeyName;
    private Integer totalRaces;
    private Integer firstPlaces;
    private Integer secondPlaces;
    private Integer thirdPlaces;
    private Double winRate;
    private List<JockeyHistoryRecordDto> historyRecords;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class JockeyHistoryRecordDto {
        private String raceId;
        private String raceName;
        private LocalDate raceDate;
        private String horseId;
        private String horseName;
        private Integer resultNumber;
        private Float weight;
        private Float resultTime;
        private String prizeMoney;
    }
}
