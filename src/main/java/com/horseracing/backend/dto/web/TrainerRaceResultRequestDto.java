package com.horseracing.backend.dto.web;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainerRaceResultRequestDto {

    @NotBlank(message = "Trainer ID must not be blank")
    private String trainerId;

    private Integer page;

    private Integer size;
}
