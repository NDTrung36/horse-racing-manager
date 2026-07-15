package com.horseracing.backend.controller.app;

import com.horseracing.backend.dto.app.RaceResponseDto;
import com.horseracing.backend.dto.app.RaceSaveRequestDto;
import com.horseracing.backend.entity.Race;
import com.horseracing.backend.exception.ResourceNotFoundException;
import com.horseracing.backend.mapper.RaceMapper;
import com.horseracing.backend.repository.RaceRepository;
import com.horseracing.backend.service.RaceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/race")
@RequiredArgsConstructor
public class RaceAppController {

    private final RaceService raceService;
    private final RaceRepository raceRepository;
    private final RaceMapper raceMapper;

    /** POST /race/save */
    @PostMapping("/save")
    public ResponseEntity<RaceResponseDto> save(@Valid @RequestBody RaceSaveRequestDto dto) {
        return ResponseEntity.ok(raceService.save(dto));
    }

    /** GET /race/find-race?id= */
    @GetMapping("/find-race")
    public ResponseEntity<RaceResponseDto> findRace(@RequestParam("id") String raceId) {
        Race race = raceRepository.findByRaceId(raceId)
                .orElseThrow(() -> new ResourceNotFoundException("Race không tồn tại với raceId: " + raceId));
        return ResponseEntity.ok(raceMapper.toAppResponseDto(race));
    }
}
