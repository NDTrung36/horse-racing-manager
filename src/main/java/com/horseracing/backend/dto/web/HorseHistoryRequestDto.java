package com.horseracing.backend.dto.web;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HorseHistoryRequestDto {

    @NotBlank(message = "Horse ID must not be blank")
    private String horseId;

    private Integer page;

    private Integer size;
}
