package com.horseracing.backend.dto.web;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RaceListRequestDto {

    private String name;

    private String level;

    private Integer areaType;

    private String direction;

    private Integer page;

    private Integer size;
}
