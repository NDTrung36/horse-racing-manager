package com.horseracing.backend.controller.app;

import com.horseracing.backend.dto.app.RaceDetailResponseDto;
import com.horseracing.backend.dto.app.RaceDetailSaveRequestDto;
import com.horseracing.backend.service.RaceDetailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/app/race-detail")
@RequiredArgsConstructor
public class RaceDetailAppController {

    private final RaceDetailService raceDetailService;

    /** POST /app/race-detail/save */
    @PostMapping("/save")
    public ResponseEntity<RaceDetailResponseDto> save(
            @Valid @RequestBody RaceDetailSaveRequestDto dto) {
        return ResponseEntity.ok(raceDetailService.save(dto));
    }
}
