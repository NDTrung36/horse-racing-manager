package com.horseracing.backend.controller.web;

import com.horseracing.backend.dto.web.RaceDetailListRequestDto;
import com.horseracing.backend.dto.web.RaceDetailListResponseDto;
import com.horseracing.backend.service.RaceDetailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/race-detail")
@RequiredArgsConstructor
public class RaceDetailWebController {

    private final RaceDetailService raceDetailService;

    /** POST /api/race-detail/list-race-details */
    @PostMapping("/list-race-details")
    public ResponseEntity<RaceDetailListResponseDto> listRaceDetails(
            @Valid @RequestBody RaceDetailListRequestDto request) {
        return ResponseEntity.ok(raceDetailService.listRaceDetails(request));
    }
}
