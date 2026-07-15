package com.horseracing.backend.controller.app;

import com.horseracing.backend.dto.app.RaceDetailResponseDto;
import com.horseracing.backend.dto.app.RaceDetailSaveRequestDto;
import com.horseracing.backend.entity.RaceDetail;
import com.horseracing.backend.exception.ResourceNotFoundException;
import com.horseracing.backend.mapper.RaceDetailMapper;
import com.horseracing.backend.repository.RaceDetailRepository;
import com.horseracing.backend.service.RaceDetailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/race-detail")
@RequiredArgsConstructor
public class RaceDetailAppController {

    private final RaceDetailService raceDetailService;
    private final RaceDetailRepository raceDetailRepository;
    private final RaceDetailMapper raceDetailMapper;

    /** POST /race-detail/save */
    @PostMapping("/save")
    public ResponseEntity<RaceDetailResponseDto> save(
            @Valid @RequestBody RaceDetailSaveRequestDto dto) {
        return ResponseEntity.ok(raceDetailService.save(dto));
    }

    /** GET /race-detail/find-list-race-detail?raceId= */
    @GetMapping("/find-list-race-detail")
    public ResponseEntity<List<RaceDetailResponseDto>> findListRaceDetail(@RequestParam("raceId") String raceId) {
        List<RaceDetail> details = raceDetailRepository.findByRaceId(raceId);
        List<RaceDetailResponseDto> response = details.stream()
                .map(raceDetailMapper::toAppResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    /** GET /race-detail/find-race-detail?raceId=&horseId= */
    @GetMapping("/find-race-detail")
    public ResponseEntity<RaceDetailResponseDto> findRaceDetail(
            @RequestParam("raceId") String raceId,
            @RequestParam("horseId") String horseId) {
        RaceDetail detail = raceDetailRepository.findByRaceIdAndHorseId(raceId, horseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "RaceDetail không tồn tại với raceId: " + raceId + " và horseId: " + horseId));
        return ResponseEntity.ok(raceDetailMapper.toAppResponseDto(detail));
    }
}
