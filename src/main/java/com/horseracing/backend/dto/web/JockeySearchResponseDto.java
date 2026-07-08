package com.horseracing.backend.dto.web;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JockeySearchResponseDto {

    private List<JockeyResponseDto> jockeys;
    private Long totalElements;
    private Integer totalPages;
}
