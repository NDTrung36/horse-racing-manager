package com.horseracing.backend.controller.web;

import com.horseracing.backend.dto.web.RaceListRequestDto;
import com.horseracing.backend.dto.web.RaceListResponseDto;
import com.horseracing.backend.service.RaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/race")
@RequiredArgsConstructor
public class RaceWebController {

    private final RaceService raceService;

    /** POST /api/race/list-race */
    @PostMapping("/list-race")
    public ResponseEntity<RaceListResponseDto> listRaces(@RequestBody RaceListRequestDto request) {
        return ResponseEntity.ok(raceService.listRaces(request));
    }
}
