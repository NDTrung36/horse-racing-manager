package com.horseracing.backend.dto.app;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RaceResponseDto {

    // TODO xác nhận có cần expose không
    private Long id;

    private String address;

    private Integer countNumber;

    private Integer countDay;

    private LocalDateTime createdAt;

    private String direction;

    private String level;

    private String name;

    private String raceId;

    private Integer raceLength;

    private String rNumber;

    private String raceType;

    private LocalDateTime startTime;

    private String prizeMoney;

    private String trackDirection;

    private Integer numberHorses;

    private Integer areaType;

    private Integer levelId;

    @JsonProperty("rNumber")
    public String getRNumber() {
        return rNumber;
    }

    @JsonProperty("rNumber")
    public void setRNumber(String rNumber) {
        this.rNumber = rNumber;
    }
}
