package com.horseracing.backend.dto.app;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JockeySaveRequestDto {

    private String birthPlace;

    private LocalDate birthday;

    private Integer debutYear;

    private String distance;

    private Integer height;

    @NotBlank(message = "Jockey ID must not be blank")
    private String jockeyId;

    private String name;

    private Integer weight;
}
