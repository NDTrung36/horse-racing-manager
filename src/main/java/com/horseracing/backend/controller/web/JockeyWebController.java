package com.horseracing.backend.controller.web;

import com.horseracing.backend.dto.web.JockeyHistoryRequestDto;
import com.horseracing.backend.dto.web.JockeyHistoryResponseDto;
import com.horseracing.backend.dto.web.JockeyResponseDto;
import com.horseracing.backend.dto.web.JockeySearchRequestDto;
import com.horseracing.backend.dto.web.JockeySearchResponseDto;
import com.horseracing.backend.service.JockeyService;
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
@RequestMapping("/api/jockey")
@RequiredArgsConstructor
public class JockeyWebController {

    private final JockeyService jockeyService;

    /** GET /api/jockey/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<JockeyResponseDto> findByJockeyId(@PathVariable("id") String jockeyId) {
        return ResponseEntity.ok(jockeyService.findByJockeyId(jockeyId));
    }

    /** POST /api/jockey/search */
    @PostMapping("/search")
    public ResponseEntity<JockeySearchResponseDto> search(
            @RequestBody JockeySearchRequestDto request) {
        return ResponseEntity.ok(jockeyService.searchJockeys(request));
    }

    /** POST /api/jockey/history-jockey */
    @PostMapping("/history-jockey")
    public ResponseEntity<JockeyHistoryResponseDto> getHistory(
            @Valid @RequestBody JockeyHistoryRequestDto request) {
        return ResponseEntity.ok(jockeyService.getJockeyHistory(request));
    }
}
