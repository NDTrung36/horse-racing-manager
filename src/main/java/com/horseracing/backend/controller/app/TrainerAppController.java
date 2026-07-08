package com.horseracing.backend.controller.app;

import com.horseracing.backend.dto.app.TrainerResponseDto;
import com.horseracing.backend.dto.app.TrainerSaveRequestDto;
import com.horseracing.backend.service.TrainerService;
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
@RequestMapping("/app/trainer")
@RequiredArgsConstructor
public class TrainerAppController {

    private final TrainerService trainerService;

    /** POST /app/trainer/save */
    @PostMapping("/save")
    public ResponseEntity<TrainerResponseDto> save(@Valid @RequestBody TrainerSaveRequestDto dto) {
        return ResponseEntity.ok(trainerService.save(dto));
    }

    /** GET /app/trainer/find-by-id?trainerId=xxx */
    @GetMapping("/find-by-id")
    public ResponseEntity<com.horseracing.backend.dto.web.TrainerResponseDto> findByTrainerId(
            @RequestParam String trainerId) {
        return ResponseEntity.ok(trainerService.findByTrainerId(trainerId));
    }
}
