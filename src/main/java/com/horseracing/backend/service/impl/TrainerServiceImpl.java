package com.horseracing.backend.service.impl;

import com.horseracing.backend.dto.app.TrainerResponseDto;
import com.horseracing.backend.dto.app.TrainerSaveRequestDto;
import com.horseracing.backend.dto.web.TrainerHistoryRequestDto;
import com.horseracing.backend.dto.web.TrainerHistoryResponseDto;
import com.horseracing.backend.dto.web.TrainerRaceResultRequestDto;
import com.horseracing.backend.dto.web.TrainerRaceResultResponseDto;
import com.horseracing.backend.entity.Horse;
import com.horseracing.backend.entity.Jockey;
import com.horseracing.backend.entity.Race;
import com.horseracing.backend.entity.RaceDetail;
import com.horseracing.backend.entity.Trainer;
import com.horseracing.backend.exception.ResourceNotFoundException;
import com.horseracing.backend.mapper.TrainerMapper;
import com.horseracing.backend.repository.HorseRepository;
import com.horseracing.backend.repository.JockeyRepository;
import com.horseracing.backend.repository.RaceDetailRepository;
import com.horseracing.backend.repository.RaceRepository;
import com.horseracing.backend.repository.TrainerRepository;
import com.horseracing.backend.service.TrainerService;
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
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainerServiceImpl implements TrainerService {

    private final TrainerRepository trainerRepository;
    private final TrainerMapper trainerMapper;
    private final RaceDetailRepository raceDetailRepository;
    private final RaceRepository raceRepository;
    private final HorseRepository horseRepository;
    private final JockeyRepository jockeyRepository;

    @Override
    @Transactional
    public TrainerResponseDto save(TrainerSaveRequestDto dto) {
        Optional<Trainer> existing = trainerRepository.findByTrainerId(dto.getTrainerId());

        Trainer trainer;
        if (existing.isPresent()) {
            trainer = existing.get();
            trainerMapper.updateEntityFromDto(trainer, dto);
        } else {
            trainer = trainerMapper.toEntity(dto);
            trainer.setCreatedAt(LocalDateTime.now());
        }

        trainer = trainerRepository.save(trainer);
        return trainerMapper.toAppResponseDto(trainer);
    }

    @Override
    @Transactional(readOnly = true)
    public com.horseracing.backend.dto.web.TrainerResponseDto findByTrainerId(String trainerId) {
        Trainer trainer = trainerRepository.findByTrainerId(trainerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Trainer không tồn tại với trainerId: " + trainerId));
        return trainerMapper.toWebResponseDto(trainer);
    }

    @Override
    @Transactional(readOnly = true)
    public TrainerRaceResultResponseDto getTrainerRaceResult(TrainerRaceResultRequestDto request) {
        Trainer trainer = trainerRepository.findByTrainerId(request.getTrainerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Trainer không tồn tại với trainerId: " + request.getTrainerId()));

        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        Pageable pageable = PageRequest.of(page, size);

        Page<RaceDetail> raceDetailPage = raceDetailRepository
                .findByTrainerId(request.getTrainerId(), pageable);

        // === FIX N+1: Batch fetch Race, Horse, Jockey ===
        List<RaceDetail> content = raceDetailPage.getContent();

        Set<String> raceIds = content.stream()
                .map(RaceDetail::getRaceId).collect(Collectors.toSet());
        Set<String> horseIds = content.stream()
                .map(RaceDetail::getHorseId).collect(Collectors.toSet());
        Set<String> jockeyIds = content.stream()
                .map(RaceDetail::getJockeyId)
                .filter(id -> id != null).collect(Collectors.toSet());

        Map<String, Race> raceMap = raceIds.isEmpty()
                ? Map.of()
                : raceRepository.findByRaceIdIn(new ArrayList<>(raceIds)).stream()
                        .collect(Collectors.toMap(Race::getRaceId, Function.identity()));
        Map<String, Horse> horseMap = horseIds.isEmpty()
                ? Map.of()
                : horseRepository.findByHorseIdIn(new ArrayList<>(horseIds)).stream()
                        .collect(Collectors.toMap(Horse::getHorseId, Function.identity()));
        Map<String, Jockey> jockeyMap = jockeyIds.isEmpty()
                ? Map.of()
                : jockeyRepository.findByJockeyIdIn(new ArrayList<>(jockeyIds)).stream()
                        .collect(Collectors.toMap(Jockey::getJockeyId, Function.identity()));

        List<TrainerRaceResultResponseDto.RaceResultDto> results = new ArrayList<>();
        for (RaceDetail rd : content) {
            Race race = raceMap.get(rd.getRaceId());
            Horse horse = horseMap.get(rd.getHorseId());
            Jockey jockey = rd.getJockeyId() != null ? jockeyMap.get(rd.getJockeyId()) : null;

            results.add(TrainerRaceResultResponseDto.RaceResultDto.builder()
                    .raceId(rd.getRaceId())
                    .raceName(race != null ? race.getName() : null)
                    .resultNumber(rd.getResultNumber())
                    .horseId(rd.getHorseId())
                    .horseName(horse != null ? horse.getName() : null)
                    .jockeyId(rd.getJockeyId())
                    .jockeyName(jockey != null ? jockey.getName() : null)
                    .resultTime(rd.getResultTime())
                    .prizeMoney(rd.getPrizeMoney())
                    .build());
        }

        return TrainerRaceResultResponseDto.builder()
                .trainerId(trainer.getTrainerId())
                .trainerName(trainer.getName())
                .raceResults(results)
                .totalElements(raceDetailPage.getTotalElements())
                .totalPages(raceDetailPage.getTotalPages())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public TrainerHistoryResponseDto getTrainerHistory(TrainerHistoryRequestDto request) {
        Trainer trainer = trainerRepository.findByTrainerId(request.getTrainerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Trainer không tồn tại với trainerId: " + request.getTrainerId()));

        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        Pageable pageable = PageRequest.of(page, size);

        Page<RaceDetail> raceDetailPage = raceDetailRepository
                .findByTrainerId(request.getTrainerId(), pageable);

        // === FIX N+1: Batch fetch Race và Horse ===
        // (Bonus fix: trước đây gọi findByRaceId 2 lần/bản ghi — giờ gom hết vào 1 batch)
        List<RaceDetail> content = raceDetailPage.getContent();

        Set<String> raceIds = content.stream()
                .map(RaceDetail::getRaceId).collect(Collectors.toSet());
        Set<String> horseIds = content.stream()
                .map(RaceDetail::getHorseId).collect(Collectors.toSet());

        Map<String, Race> raceMap = raceIds.isEmpty()
                ? Map.of()
                : raceRepository.findByRaceIdIn(new ArrayList<>(raceIds)).stream()
                        .collect(Collectors.toMap(Race::getRaceId, Function.identity()));
        Map<String, Horse> horseMap = horseIds.isEmpty()
                ? Map.of()
                : horseRepository.findByHorseIdIn(new ArrayList<>(horseIds)).stream()
                        .collect(Collectors.toMap(Horse::getHorseId, Function.identity()));

        List<TrainerHistoryResponseDto.HistoryRecordDto> historyRecords = new ArrayList<>();
        for (RaceDetail rd : content) {
            Race race = raceMap.get(rd.getRaceId());
            Horse horse = horseMap.get(rd.getHorseId());

            historyRecords.add(TrainerHistoryResponseDto.HistoryRecordDto.builder()
                    .raceId(rd.getRaceId())
                    .raceName(race != null ? race.getName() : null)
                    .raceDate(race != null && race.getStartTime() != null
                            ? race.getStartTime().toLocalDate() : null)
                    .horseId(rd.getHorseId())
                    .horseName(horse != null ? horse.getName() : null)
                    .resultNumber(rd.getResultNumber())
                    .prizeMoney(rd.getPrizeMoney())
                    .build());
        }

        // === FIX LOGIC THỐNG KÊ: Dùng aggregate query tính trên TOÀN BỘ dữ liệu ===
        int totalRaces = (int) raceDetailPage.getTotalElements();

        Object[] placements = raceDetailRepository.countPlacementsByTrainerId(request.getTrainerId());
        int firstPlaces = ((Number) placements[0]).intValue();
        int secondPlaces = ((Number) placements[1]).intValue();
        int thirdPlaces = ((Number) placements[2]).intValue();

        double winRate = totalRaces > 0 ? (double) firstPlaces / totalRaces : 0.0;

        return TrainerHistoryResponseDto.builder()
                .trainerId(trainer.getTrainerId())
                .trainerName(trainer.getName())
                .totalRaces(totalRaces)
                .firstPlaces(firstPlaces)
                .secondPlaces(secondPlaces)
                .thirdPlaces(thirdPlaces)
                .winRate(winRate)
                .historyRecords(historyRecords)
                .build();
    }
}
