package com.horseracing.backend.dto.web;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RaceDetailListRequestDto {

    @NotBlank(message = "Race ID must not be blank")
    private String raceId;

    private Integer page;

    private Integer size;
}
