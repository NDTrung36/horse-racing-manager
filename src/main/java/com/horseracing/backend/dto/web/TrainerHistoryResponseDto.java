package com.horseracing.backend.dto.web;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainerHistoryResponseDto {

    private String trainerId;
    private String trainerName;
    private Integer totalRaces;
    private Integer firstPlaces;
    private Integer secondPlaces;
    private Integer thirdPlaces;
    private Double winRate;
    private List<HistoryRecordDto> historyRecords;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class HistoryRecordDto {
        private String raceId;
        private String raceName;
        private LocalDate raceDate;
        private String horseId;
        private String horseName;
        private Integer resultNumber;
        private String prizeMoney;
    }
}
