package com.horseracing.backend.dto.app;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OwnerResponseDto {

    // TODO xác nhận có cần expose không
    private Long id;

    private String competitionClothes;

    private LocalDateTime createdAt;

    private String name;

    private String ownerId;
}
