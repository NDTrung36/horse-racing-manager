package com.horseracing.backend.controller.app;

import com.horseracing.backend.dto.app.JockeyResponseDto;
import com.horseracing.backend.dto.app.JockeySaveRequestDto;
import com.horseracing.backend.service.JockeyService;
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
@RequestMapping("/app/jockey")
@RequiredArgsConstructor
public class JockeyAppController {

    private final JockeyService jockeyService;

    /** POST /app/jockey/save */
    @PostMapping("/save")
    public ResponseEntity<JockeyResponseDto> save(@Valid @RequestBody JockeySaveRequestDto dto) {
        return ResponseEntity.ok(jockeyService.save(dto));
    }

    /** GET /app/jockey/find-by-id?jockeyId=xxx */
    @GetMapping("/find-by-id")
    public ResponseEntity<com.horseracing.backend.dto.web.JockeyResponseDto> findByJockeyId(
            @RequestParam String jockeyId) {
        return ResponseEntity.ok(jockeyService.findByJockeyId(jockeyId));
    }
}
