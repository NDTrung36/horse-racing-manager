package com.horseracing.backend.dto.web;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JockeySearchRequestDto {

    private String name;

    private String birthPlace;

    private Integer page;

    private Integer size;
}
