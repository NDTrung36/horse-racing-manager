package com.horseracing.backend.controller.web;

import com.horseracing.backend.dto.web.TrainerHistoryRequestDto;
import com.horseracing.backend.dto.web.TrainerHistoryResponseDto;
import com.horseracing.backend.dto.web.TrainerRaceResultRequestDto;
import com.horseracing.backend.dto.web.TrainerRaceResultResponseDto;
import com.horseracing.backend.dto.web.TrainerResponseDto;
import com.horseracing.backend.service.TrainerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trainer")
@RequiredArgsConstructor
public class TrainerWebController {

    private final TrainerService trainerService;

    /** GET /api/trainer/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<TrainerResponseDto> findByTrainerId(@PathVariable("id") String trainerId) {
        return ResponseEntity.ok(trainerService.findByTrainerId(trainerId));
    }

    /** POST /api/trainer/race-result */
    @PostMapping("/race-result")
    public ResponseEntity<TrainerRaceResultResponseDto> getRaceResult(
            @Valid @RequestBody TrainerRaceResultRequestDto request) {
        return ResponseEntity.ok(trainerService.getTrainerRaceResult(request));
    }

    /** POST /api/trainer/history-trainer */
    @PostMapping("/history-trainer")
    public ResponseEntity<TrainerHistoryResponseDto> getHistory(
            @Valid @RequestBody TrainerHistoryRequestDto request) {
        return ResponseEntity.ok(trainerService.getTrainerHistory(request));
    }
}
