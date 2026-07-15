package com.horseracing.backend.controller.app;

import com.horseracing.backend.dto.app.OwnerResponseDto;
import com.horseracing.backend.dto.app.OwnerSaveRequestDto;
import com.horseracing.backend.service.OwnerService;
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
@RequestMapping("/owner")
@RequiredArgsConstructor
public class OwnerAppController {

    private final OwnerService ownerService;

    /** POST /owner/save */
    @PostMapping("/save")
    public ResponseEntity<OwnerResponseDto> save(@Valid @RequestBody OwnerSaveRequestDto dto) {
        return ResponseEntity.ok(ownerService.save(dto));
    }

    /** GET /owner/find-owner?id= */
    @GetMapping("/find-owner")
    public ResponseEntity<com.horseracing.backend.dto.web.OwnerResponseDto> findByOwnerId(
            @RequestParam("id") String ownerId) {
        return ResponseEntity.ok(ownerService.findByOwnerId(ownerId));
    }
}
