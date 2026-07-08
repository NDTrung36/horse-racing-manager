package com.horseracing.backend.dto.web;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JockeyHistoryRequestDto {

    @NotBlank(message = "Jockey ID must not be blank")
    private String jockeyId;

    private Integer page;

    private Integer size;
}
