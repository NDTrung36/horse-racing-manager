package com.horseracing.backend.dto.web;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OwnerHistoryRequestDto {

    @NotBlank(message = "Owner ID must not be blank")
    private String ownerId;

    private Integer page;

    private Integer size;
}
