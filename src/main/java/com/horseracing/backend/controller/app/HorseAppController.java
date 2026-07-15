package com.horseracing.backend.controller.app;

import com.horseracing.backend.dto.app.HorseResponseDto;
import com.horseracing.backend.dto.app.HorseSaveRequestDto;
import com.horseracing.backend.service.HorseService;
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
@RequestMapping("/horse")
@RequiredArgsConstructor
public class HorseAppController {

    private final HorseService horseService;

    /** POST /horse/save */
    @PostMapping("/save")
    public ResponseEntity<HorseResponseDto> save(@Valid @RequestBody HorseSaveRequestDto dto) {
        return ResponseEntity.ok(horseService.save(dto));
    }

    /** GET /horse/find-horse?id= */
    @GetMapping("/find-horse")
    public ResponseEntity<com.horseracing.backend.dto.web.HorseResponseDto> findByHorseId(
            @RequestParam("id") String horseId) {
        return ResponseEntity.ok(horseService.findByHorseId(horseId));
    }
}
