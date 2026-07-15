package com.horseracing.backend.controller.app;

import com.horseracing.backend.dto.app.BreederResponseDto;
import com.horseracing.backend.dto.app.BreederSaveRequestDto;
import com.horseracing.backend.service.BreederService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/breeder")
@RequiredArgsConstructor
public class BreederAppController {

    private final BreederService breederService;

    /** POST /breeder — Upsert một Breeder */
    @PostMapping
    public ResponseEntity<BreederResponseDto> save(@Valid @RequestBody BreederSaveRequestDto dto) {
        return ResponseEntity.ok(breederService.save(dto));
    }

    /** GET /breeder/{id} — Tìm Breeder theo id */
    @GetMapping("/{id}")
    public ResponseEntity<BreederResponseDto> findByBreederId(@PathVariable("id") String id) {
        return ResponseEntity.ok(breederService.findByBreederId(id));
    }
}
