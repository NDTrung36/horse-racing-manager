package com.horseracing.backend.dto.web;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainerRaceResultResponseDto {

    private String trainerId;
    private String trainerName;
    private List<RaceResultDto> raceResults;
    private Long totalElements;
    private Integer totalPages;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RaceResultDto {
        private String raceId;
        private String raceName;
        private Integer resultNumber;
        private String horseId;
        private String horseName;
        private String jockeyId;
        private String jockeyName;
        private Float resultTime;
        private String prizeMoney;
    }
}
