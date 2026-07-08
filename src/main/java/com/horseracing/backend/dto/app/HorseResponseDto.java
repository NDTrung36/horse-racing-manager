package com.horseracing.backend.dto.app;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HorseResponseDto {

    // TODO xác nhận có cần expose không
    private Long id;

    private LocalDate birthday;

    private String breederId;

    private Double buyPrice;

    private LocalDateTime createdAt;

    private String engName;

    private String horseBrother;

    private String horseFather;

    private String horseId;

    private String horseMother;

    private String horseMotherFather;

    private String name;

    private String origin;

    private String ownerId;

    private Double priceWonCenter;

    private Double priceWonLocal;

    private Boolean sex;

    private String trainerId;

    private String identification;
}
