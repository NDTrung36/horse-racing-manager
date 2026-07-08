package com.horseracing.backend.dto.web;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JockeyResponseDto {

    // TODO xác nhận có cần expose không
    private Long id;

    private String birthPlace;

    private LocalDate birthday;

    private LocalDateTime createdAt;

    private Integer debutYear;

    private String distance;

    private Integer height;

    private String jockeyId;

    private String name;

    private Integer weight;
}
