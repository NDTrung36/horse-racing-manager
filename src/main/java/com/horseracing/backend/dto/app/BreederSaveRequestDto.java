package com.horseracing.backend.dto.app;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BreederSaveRequestDto {

    private String location;
    
    private String name;

    @NotBlank(message = "Breeder ID must not be blank")
    private String breederId;
}
