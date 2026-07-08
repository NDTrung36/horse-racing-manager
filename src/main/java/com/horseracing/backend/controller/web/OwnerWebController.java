package com.horseracing.backend.controller.web;

import com.horseracing.backend.dto.web.OwnerHistoryRequestDto;
import com.horseracing.backend.dto.web.OwnerHistoryResponseDto;
import com.horseracing.backend.dto.web.OwnerRaceResultRequestDto;
import com.horseracing.backend.dto.web.OwnerRaceResultResponseDto;
import com.horseracing.backend.dto.web.OwnerResponseDto;
import com.horseracing.backend.service.OwnerService;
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
@RequestMapping("/api/owner")
@RequiredArgsConstructor
public class OwnerWebController {

    private final OwnerService ownerService;

    /** GET /api/owner/{id} */
    @GetMapping("/{id}")
    public ResponseEntity<OwnerResponseDto> findByOwnerId(@PathVariable("id") String ownerId) {
        return ResponseEntity.ok(ownerService.findByOwnerId(ownerId));
    }

    /** POST /api/owner/race-result */
    @PostMapping("/race-result")
    public ResponseEntity<OwnerRaceResultResponseDto> getRaceResult(
            @Valid @RequestBody OwnerRaceResultRequestDto request) {
        return ResponseEntity.ok(ownerService.getOwnerRaceResult(request));
    }

    /** POST /api/owner/history-owner */
    @PostMapping("/history-owner")
    public ResponseEntity<OwnerHistoryResponseDto> getHistory(
            @Valid @RequestBody OwnerHistoryRequestDto request) {
        return ResponseEntity.ok(ownerService.getOwnerHistory(request));
    }
}
