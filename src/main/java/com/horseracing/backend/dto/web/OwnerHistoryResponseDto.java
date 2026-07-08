package com.horseracing.backend.dto.web;

import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OwnerHistoryResponseDto {

    private String ownerId;
    private String ownerName;
    private Integer totalRaces;
    private Integer firstPlaces;
    private Integer secondPlaces;
    private Integer thirdPlaces;
    private List<OwnerHistoryRecordDto> historyRecords;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OwnerHistoryRecordDto {
        private String raceId;
        private String raceName;
        private LocalDate raceDate;
        private String horseId;
        private String horseName;
        private Integer resultNumber;
        private String trainerId;
        private String trainerName;
        private String prizeMoney;
    }
}
