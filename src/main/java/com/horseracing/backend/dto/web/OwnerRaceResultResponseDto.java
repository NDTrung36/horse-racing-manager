package com.horseracing.backend.dto.web;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OwnerRaceResultResponseDto {

    private String ownerId;
    private String ownerName;
    private List<OwnerRaceResultDto> raceResults;
    private Long totalElements;
    private Integer totalPages;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OwnerRaceResultDto {
        private String raceId;
        private String raceName;
        private String horseId;
        private String horseName;
        private Integer resultNumber;
        private String jockeyId;
        private String jockeyName;
        private String prizeMoney;
    }
}
