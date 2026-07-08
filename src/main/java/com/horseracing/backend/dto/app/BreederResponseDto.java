package com.horseracing.backend.dto.app;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BreederResponseDto {

    // TODO xác nhận có cần expose không
    private Long id;

    private String location;

    private String name;

    private String breederId;

    private LocalDateTime createdAt;
}
