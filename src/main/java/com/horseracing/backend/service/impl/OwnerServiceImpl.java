package com.horseracing.backend.service.impl;

import com.horseracing.backend.dto.app.OwnerResponseDto;
import com.horseracing.backend.dto.app.OwnerSaveRequestDto;
import com.horseracing.backend.dto.web.OwnerHistoryRequestDto;
import com.horseracing.backend.dto.web.OwnerHistoryResponseDto;
import com.horseracing.backend.dto.web.OwnerRaceResultRequestDto;
import com.horseracing.backend.dto.web.OwnerRaceResultResponseDto;
import com.horseracing.backend.entity.Horse;
import com.horseracing.backend.entity.Jockey;
import com.horseracing.backend.entity.Owner;
import com.horseracing.backend.entity.Race;
import com.horseracing.backend.entity.RaceDetail;
import com.horseracing.backend.entity.Trainer;
import com.horseracing.backend.exception.ResourceNotFoundException;
import com.horseracing.backend.mapper.OwnerMapper;
import com.horseracing.backend.repository.HorseRepository;
import com.horseracing.backend.repository.JockeyRepository;
import com.horseracing.backend.repository.OwnerRepository;
import com.horseracing.backend.repository.RaceDetailRepository;
import com.horseracing.backend.repository.RaceRepository;
import com.horseracing.backend.repository.TrainerRepository;
import com.horseracing.backend.service.OwnerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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

        Page<RaceDetail> raceDetailPage = raceDetailRepository
                .findByHorseIdIn(horseIds, pageable);

        List<OwnerRaceResultResponseDto.OwnerRaceResultDto> results = new ArrayList<>();
        for (RaceDetail rd : raceDetailPage.getContent()) {
            String raceName = raceRepository.findByRaceId(rd.getRaceId())
                    .map(Race::getName).orElse(null);
            String horseName = horseRepository.findByHorseId(rd.getHorseId())
                    .map(Horse::getName).orElse(null);
            String jockeyName = rd.getJockeyId() != null
                    ? jockeyRepository.findByJockeyId(rd.getJockeyId())
                            .map(Jockey::getName).orElse(null)
                    : null;

            results.add(OwnerRaceResultResponseDto.OwnerRaceResultDto.builder()
                    .raceId(rd.getRaceId())
                    .raceName(raceName)
                    .horseId(rd.getHorseId())
                    .horseName(horseName)
                    .resultNumber(rd.getResultNumber())
                    .jockeyId(rd.getJockeyId())
                    .jockeyName(jockeyName)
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
                    .ownerId(owner.getOwnerId())
                    .ownerName(owner.getName())
                    .totalRaces(0)
                    .firstPlaces(0)
                    .secondPlaces(0)
                    .thirdPlaces(0)
                    .historyRecords(new ArrayList<>())
                    .build();
        }

        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        Pageable pageable = PageRequest.of(page, size);

        Page<RaceDetail> raceDetailPage = raceDetailRepository
                .findByHorseIdIn(horseIds, pageable);

        int firstPlaces = 0, secondPlaces = 0, thirdPlaces = 0;
        List<OwnerHistoryResponseDto.OwnerHistoryRecordDto> records = new ArrayList<>();

        for (RaceDetail rd : raceDetailPage.getContent()) {
            if (rd.getResultNumber() != null) {
                if (rd.getResultNumber() == 1) firstPlaces++;
                else if (rd.getResultNumber() == 2) secondPlaces++;
                else if (rd.getResultNumber() == 3) thirdPlaces++;
            }

            Race race = raceRepository.findByRaceId(rd.getRaceId()).orElse(null);
            String horseName = horseRepository.findByHorseId(rd.getHorseId())
                    .map(Horse::getName).orElse(null);
            String trainerName = rd.getTrainerId() != null
                    ? trainerRepository.findByTrainerId(rd.getTrainerId())
                            .map(Trainer::getName).orElse(null)
                    : null;

            records.add(OwnerHistoryResponseDto.OwnerHistoryRecordDto.builder()
                    .raceId(rd.getRaceId())
                    .raceName(race != null ? race.getName() : null)
                    .raceDate(race != null && race.getStartTime() != null
                            ? race.getStartTime().toLocalDate() : null)
                    .horseId(rd.getHorseId())
                    .horseName(horseName)
                    .resultNumber(rd.getResultNumber())
                    .trainerId(rd.getTrainerId())
                    .trainerName(trainerName)
                    .prizeMoney(rd.getPrizeMoney())
                    .build());
        }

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
