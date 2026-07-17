package com.horseracing.backend.service.impl;

import com.horseracing.backend.dto.app.OwnerResponseDto;
import com.horseracing.backend.dto.app.OwnerSaveRequestDto;
import com.horseracing.backend.dto.web.OwnerHistoryRequestDto;
import com.horseracing.backend.dto.web.OwnerHistoryResponseDto;
import com.horseracing.backend.dto.web.OwnerRaceResultRequestDto;
import com.horseracing.backend.dto.web.OwnerRaceResultResponseDto;
import com.horseracing.backend.entity.*;
import com.horseracing.backend.exception.ResourceNotFoundException;
import com.horseracing.backend.mapper.OwnerMapper;
import com.horseracing.backend.repository.*;
import com.horseracing.backend.service.OwnerService;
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
public class OwnerServiceImpl implements OwnerService {

    private final OwnerRepository ownerRepository;
    private final OwnerMapper ownerMapper;
    private final HorseRepository horseRepository;
    private final RaceDetailRepository raceDetailRepository;
    private final RaceRepository raceRepository;
    private final JockeyRepository jockeyRepository;
    private final TrainerRepository trainerRepository;

    @Override
    @Transactional
    public OwnerResponseDto save(OwnerSaveRequestDto dto) {
        Optional<Owner> existing = ownerRepository.findByOwnerId(dto.getOwnerId());

        Owner owner;
        if (existing.isPresent()) {
            owner = existing.get();
            ownerMapper.updateEntityFromDto(owner, dto);
        } else {
            owner = ownerMapper.toEntity(dto);
            owner.setCreatedAt(LocalDateTime.now());
        }

        owner = ownerRepository.save(owner);
        return ownerMapper.toAppResponseDto(owner);
    }

    @Override
    @Transactional(readOnly = true)
    public com.horseracing.backend.dto.web.OwnerResponseDto findByOwnerId(String ownerId) {
        Owner owner = ownerRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Owner không tồn tại với ownerId: " + ownerId));
        return ownerMapper.toWebResponseDto(owner);
    }

    /**
     * Join gián tiếp: race_detail không có owner_id.
     * Bước 1: Tìm tất cả Horse có ownerId = X
     * Bước 2: Lấy list horseId
     * Bước 3: Tìm RaceDetail có horseId nằm trong list đó
     */
    @Override
    @Transactional(readOnly = true)
    public OwnerRaceResultResponseDto getOwnerRaceResult(OwnerRaceResultRequestDto request) {
        Owner owner = ownerRepository.findByOwnerId(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Owner không tồn tại với ownerId: " + request.getOwnerId()));

        List<String> horseIds = horseRepository.findByOwnerId(request.getOwnerId())
                .stream().map(Horse::getHorseId).collect(Collectors.toList());

        if (horseIds.isEmpty()) {
            return OwnerRaceResultResponseDto.builder()
                    .ownerId(owner.getOwnerId())
                    .ownerName(owner.getName())
                    .raceResults(new ArrayList<>())
                    .totalElements(0L)
                    .totalPages(0)
                    .build();
        }

        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        Pageable pageable = PageRequest.of(page, size);

        Page<RaceDetail> raceDetailPage = raceDetailRepository.findByHorseIdIn(horseIds, pageable);

        // === FIX N+1: Batch fetch Race, Horse, Jockey ===
        List<RaceDetail> content = raceDetailPage.getContent();

        Set<String> raceIdSet = content.stream().map(RaceDetail::getRaceId).collect(Collectors.toSet());
        Set<String> horseIdSet = content.stream().map(RaceDetail::getHorseId).collect(Collectors.toSet());
        Set<String> jockeyIdSet = content.stream().map(RaceDetail::getJockeyId)
                .filter(id -> id != null).collect(Collectors.toSet());

        Map<String, Race> raceMap = raceIdSet.isEmpty() ? Map.of()
                : raceRepository.findByRaceIdIn(new ArrayList<>(raceIdSet)).stream()
                        .collect(Collectors.toMap(Race::getRaceId, Function.identity()));
        Map<String, Horse> horseMap = horseIdSet.isEmpty() ? Map.of()
                : horseRepository.findByHorseIdIn(new ArrayList<>(horseIdSet)).stream()
                        .collect(Collectors.toMap(Horse::getHorseId, Function.identity()));
        Map<String, Jockey> jockeyMap = jockeyIdSet.isEmpty() ? Map.of()
                : jockeyRepository.findByJockeyIdIn(new ArrayList<>(jockeyIdSet)).stream()
                        .collect(Collectors.toMap(Jockey::getJockeyId, Function.identity()));

        List<OwnerRaceResultResponseDto.OwnerRaceResultDto> results = new ArrayList<>();
        for (RaceDetail rd : content) {
            Race race = raceMap.get(rd.getRaceId());
            Horse horse = horseMap.get(rd.getHorseId());
            Jockey jockey = rd.getJockeyId() != null ? jockeyMap.get(rd.getJockeyId()) : null;

            results.add(OwnerRaceResultResponseDto.OwnerRaceResultDto.builder()
                    .raceId(rd.getRaceId())
                    .raceName(race != null ? race.getName() : null)
                    .horseId(rd.getHorseId())
                    .horseName(horse != null ? horse.getName() : null)
                    .resultNumber(rd.getResultNumber())
                    .jockeyId(rd.getJockeyId())
                    .jockeyName(jockey != null ? jockey.getName() : null)
                    .prizeMoney(rd.getPrizeMoney())
                    .build());
        }

        return OwnerRaceResultResponseDto.builder()
                .ownerId(owner.getOwnerId())
                .ownerName(owner.getName())
                .raceResults(results)
                .totalElements(raceDetailPage.getTotalElements())
                .totalPages(raceDetailPage.getTotalPages())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public OwnerHistoryResponseDto getOwnerHistory(OwnerHistoryRequestDto request) {
        Owner owner = ownerRepository.findByOwnerId(request.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Owner không tồn tại với ownerId: " + request.getOwnerId()));

        List<String> horseIds = horseRepository.findByOwnerId(request.getOwnerId())
                .stream().map(Horse::getHorseId).collect(Collectors.toList());

        if (horseIds.isEmpty()) {
            return OwnerHistoryResponseDto.builder()
                    .ownerId(owner.getOwnerId()).ownerName(owner.getName())
                    .totalRaces(0).firstPlaces(0).secondPlaces(0).thirdPlaces(0)
                    .historyRecords(new ArrayList<>()).build();
        }

        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        Pageable pageable = PageRequest.of(page, size);

        Page<RaceDetail> raceDetailPage = raceDetailRepository.findByHorseIdIn(horseIds, pageable);

        // === FIX N+1: Batch fetch Race, Horse, Trainer ===
        List<RaceDetail> content = raceDetailPage.getContent();

        Set<String> raceIdSet = content.stream().map(RaceDetail::getRaceId).collect(Collectors.toSet());
        Set<String> horseIdSet = content.stream().map(RaceDetail::getHorseId).collect(Collectors.toSet());
        Set<String> trainerIdSet = content.stream().map(RaceDetail::getTrainerId)
                .filter(id -> id != null).collect(Collectors.toSet());

        Map<String, Race> raceMap = raceIdSet.isEmpty() ? Map.of()
                : raceRepository.findByRaceIdIn(new ArrayList<>(raceIdSet)).stream()
                        .collect(Collectors.toMap(Race::getRaceId, Function.identity()));
        Map<String, Horse> horseMap = horseIdSet.isEmpty() ? Map.of()
                : horseRepository.findByHorseIdIn(new ArrayList<>(horseIdSet)).stream()
                        .collect(Collectors.toMap(Horse::getHorseId, Function.identity()));
        Map<String, Trainer> trainerMap = trainerIdSet.isEmpty() ? Map.of()
                : trainerRepository.findByTrainerIdIn(new ArrayList<>(trainerIdSet)).stream()
                        .collect(Collectors.toMap(Trainer::getTrainerId, Function.identity()));

        List<OwnerHistoryResponseDto.OwnerHistoryRecordDto> records = new ArrayList<>();
        for (RaceDetail rd : content) {
            Race race = raceMap.get(rd.getRaceId());
            Horse horse = horseMap.get(rd.getHorseId());
            Trainer trainer = rd.getTrainerId() != null ? trainerMap.get(rd.getTrainerId()) : null;

            records.add(OwnerHistoryResponseDto.OwnerHistoryRecordDto.builder()
                    .raceId(rd.getRaceId())
                    .raceName(race != null ? race.getName() : null)
                    .raceDate(race != null && race.getStartTime() != null
                            ? race.getStartTime().toLocalDate() : null)
                    .horseId(rd.getHorseId())
                    .horseName(horse != null ? horse.getName() : null)
                    .resultNumber(rd.getResultNumber())
                    .trainerId(rd.getTrainerId())
                    .trainerName(trainer != null ? trainer.getName() : null)
                    .prizeMoney(rd.getPrizeMoney())
                    .build());
        }

        // === FIX LOGIC THỐNG KÊ: Dùng aggregate query tính trên TOÀN BỘ dữ liệu ===
        Object[] placements = raceDetailRepository.countPlacementsByHorseIdIn(horseIds);
        int firstPlaces = ((Number) placements[0]).intValue();
        int secondPlaces = ((Number) placements[1]).intValue();
        int thirdPlaces = ((Number) placements[2]).intValue();

        return OwnerHistoryResponseDto.builder()
                .ownerId(owner.getOwnerId())
                .ownerName(owner.getName())
                .totalRaces((int) raceDetailPage.getTotalElements())
                .firstPlaces(firstPlaces)
                .secondPlaces(secondPlaces)
                .thirdPlaces(thirdPlaces)
                .historyRecords(records)
                .build();
    }
}
