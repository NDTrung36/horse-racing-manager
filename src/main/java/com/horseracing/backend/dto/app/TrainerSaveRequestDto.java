package com.horseracing.backend.dto.app;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainerSaveRequestDto {

    private String birthplace;

    private LocalDate birthday;

    private Integer debutYear;

    private String name;

    @NotBlank(message = "Trainer ID must not be blank")
    private String trainerId;
}
