package com.horseracing.backend.service.impl;

import com.horseracing.backend.dto.app.JockeyResponseDto;
import com.horseracing.backend.dto.app.JockeySaveRequestDto;
import com.horseracing.backend.dto.web.JockeyHistoryRequestDto;
import com.horseracing.backend.dto.web.JockeyHistoryResponseDto;
import com.horseracing.backend.dto.web.JockeySearchRequestDto;
import com.horseracing.backend.dto.web.JockeySearchResponseDto;
import com.horseracing.backend.entity.*;
import com.horseracing.backend.exception.ResourceNotFoundException;
import com.horseracing.backend.mapper.JockeyMapper;
import com.horseracing.backend.repository.*;
import com.horseracing.backend.service.JockeyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class JockeyServiceImpl implements JockeyService {

    private final JockeyRepository jockeyRepository;
    private final JockeyMapper jockeyMapper;
    private final RaceDetailRepository raceDetailRepository;
    private final RaceRepository raceRepository;
    private final HorseRepository horseRepository;

    @Override
    @Transactional
    public JockeyResponseDto save(JockeySaveRequestDto dto) {
        Optional<Jockey> existing = jockeyRepository.findByJockeyId(dto.getJockeyId());

        Jockey jockey;
        if (existing.isPresent()) {
            jockey = existing.get();
            jockeyMapper.updateEntityFromDto(jockey, dto);
        } else {
            jockey = jockeyMapper.toEntity(dto);
            jockey.setCreatedAt(LocalDateTime.now());
        }

        jockey = jockeyRepository.save(jockey);
        return jockeyMapper.toAppResponseDto(jockey);
    }

    @Override
    @Transactional(readOnly = true)
    public com.horseracing.backend.dto.web.JockeyResponseDto findByJockeyId(String jockeyId) {
        Jockey jockey = jockeyRepository.findByJockeyId(jockeyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Jockey không tồn tại với jockeyId: " + jockeyId));
        return jockeyMapper.toWebResponseDto(jockey);
    }

    @Override
    @Transactional(readOnly = true)
    public JockeySearchResponseDto searchJockeys(JockeySearchRequestDto request) {
        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        Pageable pageable = PageRequest.of(page, size);

        // Dùng empty string nếu null để Contains không bị lỗi
        String name = request.getName() != null ? request.getName() : "";
        String birthPlace = request.getBirthPlace() != null ? request.getBirthPlace() : "";

        Page<Jockey> jockeyPage = jockeyRepository
                .findByNameContainingAndBirthPlaceContaining(name, birthPlace, pageable);

        List<com.horseracing.backend.dto.web.JockeyResponseDto> jockeys = jockeyPage.getContent()
                .stream()
                .map(jockeyMapper::toWebResponseDto)
                .collect(Collectors.toList());

        return JockeySearchResponseDto.builder()
                .jockeys(jockeys)
                .totalElements(jockeyPage.getTotalElements())
                .totalPages(jockeyPage.getTotalPages())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public JockeyHistoryResponseDto getJockeyHistory(JockeyHistoryRequestDto request) {
        Jockey jockey = jockeyRepository.findByJockeyId(request.getJockeyId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Jockey không tồn tại với jockeyId: " + request.getJockeyId()));

        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        Pageable pageable = PageRequest.of(page, size);

        Page<RaceDetail> raceDetailPage = raceDetailRepository
                .findByJockeyId(request.getJockeyId(), pageable);

        // === FIX N+1: Batch fetch Race và Horse ===
        List<RaceDetail> content = raceDetailPage.getContent();

        Set<String> raceIds = content.stream().map(RaceDetail::getRaceId).collect(Collectors.toSet());
        Set<String> horseIds = content.stream().map(RaceDetail::getHorseId).collect(Collectors.toSet());

        Map<String, Race> raceMap = raceIds.isEmpty() ? Map.of()
                : raceRepository.findByRaceIdIn(new ArrayList<>(raceIds)).stream()
                        .collect(Collectors.toMap(Race::getRaceId, Function.identity()));
        Map<String, Horse> horseMap = horseIds.isEmpty() ? Map.of()
                : horseRepository.findByHorseIdIn(new ArrayList<>(horseIds)).stream()
                        .collect(Collectors.toMap(Horse::getHorseId, Function.identity()));

        List<JockeyHistoryResponseDto.JockeyHistoryRecordDto> records = new ArrayList<>();
        for (RaceDetail rd : content) {
            Race race = raceMap.get(rd.getRaceId());
            Horse horse = horseMap.get(rd.getHorseId());

            records.add(JockeyHistoryResponseDto.JockeyHistoryRecordDto.builder()
                    .raceId(rd.getRaceId())
                    .raceName(race != null ? race.getName() : null)
                    .raceDate(race != null && race.getStartTime() != null
                            ? race.getStartTime().toLocalDate() : null)
                    .horseId(rd.getHorseId())
                    .horseName(horse != null ? horse.getName() : null)
                    .resultNumber(rd.getResultNumber())
                    .weight(rd.getWeight())
                    .resultTime(rd.getResultTime())
                    .prizeMoney(rd.getPrizeMoney())
                    .build());
        }

        // === FIX LOGIC THỐNG KÊ: Dùng aggregate query tính trên TOÀN BỘ dữ liệu ===
        int totalRaces = (int) raceDetailPage.getTotalElements();

        Object[] placements = raceDetailRepository.countPlacementsByJockeyId(request.getJockeyId());
        int firstPlaces = ((Number) placements[0]).intValue();
        int secondPlaces = ((Number) placements[1]).intValue();
        int thirdPlaces = ((Number) placements[2]).intValue();

        double winRate = totalRaces > 0 ? (double) firstPlaces / totalRaces : 0.0;

        return JockeyHistoryResponseDto.builder()
                .jockeyId(jockey.getJockeyId())
                .jockeyName(jockey.getName())
                .totalRaces(totalRaces)
                .firstPlaces(firstPlaces)
                .secondPlaces(secondPlaces)
                .thirdPlaces(thirdPlaces)
                .winRate(winRate)
                .historyRecords(records)
                .build();
    }
}
