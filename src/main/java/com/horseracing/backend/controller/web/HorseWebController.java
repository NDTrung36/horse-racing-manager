package com.horseracing.backend.controller.web;

import com.horseracing.backend.dto.web.HorseHistoryRequestDto;
import com.horseracing.backend.dto.web.HorseHistoryResponseDto;
import com.horseracing.backend.dto.web.HorseResponseDto;
import com.horseracing.backend.service.HorseService;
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
@RequestMapping("/api/horse")
@RequiredArgsConstructor
public class HorseWebController {

    private final HorseService horseService;

    /** GET /api/horse/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<HorseResponseDto> findByHorseId(@PathVariable("id") String horseId) {
        return ResponseEntity.ok(horseService.findByHorseId(horseId));
    }

    /** POST /api/horse/history-horse */
    @PostMapping("/history-horse")
    public ResponseEntity<HorseHistoryResponseDto> getHistory(
            @Valid @RequestBody HorseHistoryRequestDto request) {
        return ResponseEntity.ok(horseService.getHorseHistory(request));
    }
}
