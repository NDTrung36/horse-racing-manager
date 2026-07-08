package com.horseracing.backend.dto.web;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RaceListResponseDto {

    private List<RaceResponseDto> races;
    private Long totalElements;
    private Integer totalPages;
}
