package com.horseracing.backend.dto.app;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OwnerSaveRequestDto {

    private String competitionClothes;

    private String name;

    @NotBlank(message = "Owner ID must not be blank")
    private String ownerId;
}
