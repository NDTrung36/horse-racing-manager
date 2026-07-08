package com.horseracing.backend.controller.app;

import com.horseracing.backend.dto.app.BreederResponseDto;
import com.horseracing.backend.dto.app.BreederSaveRequestDto;
import com.horseracing.backend.service.BreederService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/app/breeder")
@RequiredArgsConstructor
public class BreederAppController {

    private final BreederService breederService;

    /** POST /app/breeder/save — Upsert một Breeder */
    @PostMapping("/save")
    public ResponseEntity<BreederResponseDto> save(@Valid @RequestBody BreederSaveRequestDto dto) {
        return ResponseEntity.ok(breederService.save(dto));
    }

    /** GET /app/breeder/find-by-id?breederId=xxx — Tìm Breeder theo breederId */
    @GetMapping("/find-by-id")
    public ResponseEntity<BreederResponseDto> findByBreederId(@RequestParam String breederId) {
        return ResponseEntity.ok(breederService.findByBreederId(breederId));
    }
}
