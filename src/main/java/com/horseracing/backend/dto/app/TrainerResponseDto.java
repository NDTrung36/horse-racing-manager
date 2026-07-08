package com.horseracing.backend.dto.app;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainerResponseDto {

    // TODO xác nhận có cần expose không
    private Long id;

    private String birthplace;

    private LocalDate birthday;

    private LocalDateTime createdAt;

    private Integer debutYear;

    private String name;

    private String trainerId;
}
