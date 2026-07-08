package com.horseracing.backend.dto.app;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HorseSaveRequestDto {

    private LocalDate birthday;

    private String breederId;

    private Double buyPrice;

    private String engName;

    private String horseBrother;

    private String horseFather;

    @NotBlank(message = "Horse ID must not be blank")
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
