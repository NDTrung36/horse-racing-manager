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
import java.util.Optional;

/**
 * Triển khai nghiệp vụ cho Huấn luyện viên (Trainer).
 */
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

    /**
     * Thêm mới hoặc cập nhật Huấn luyện viên (Upsert).
     */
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

    /**
     * Tìm thông tin Huấn luyện viên theo trainerId.
     */
    @Override
    @Transactional(readOnly = true)
    public com.horseracing.backend.dto.web.TrainerResponseDto findByTrainerId(String trainerId) {
        Trainer trainer = trainerRepository.findByTrainerId(trainerId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Trainer không tồn tại với trainerId: " + trainerId));
        return trainerMapper.toWebResponseDto(trainer);
    }

    /**
     * Lấy danh sách kết quả các trận đua có sự tham gia huấn luyện của Huấn luyện viên.
     */
    @Override
    @Transactional(readOnly = true)
    public TrainerRaceResultResponseDto getTrainerRaceResult(TrainerRaceResultRequestDto request) {
        // 1. Kiểm tra tồn tại HLV
        Trainer trainer = trainerRepository.findByTrainerId(request.getTrainerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Trainer không tồn tại với trainerId: " + request.getTrainerId()));

        // 2. Phân trang
        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        Pageable pageable = PageRequest.of(page, size);

        // 3. Tìm danh sách chi tiết các trận đua liên quan tới trainerId này
        Page<RaceDetail> raceDetailPage = raceDetailRepository
                .findByTrainerId(request.getTrainerId(), pageable);

        // 4. Duyệt và gắn tên trận đua, tên ngựa, tên kỵ sĩ
        List<TrainerRaceResultResponseDto.RaceResultDto> results = new ArrayList<>();
        for (RaceDetail rd : raceDetailPage.getContent()) {
            String raceName = raceRepository.findByRaceId(rd.getRaceId())
                    .map(Race::getName).orElse(null);
            String horseName = horseRepository.findByHorseId(rd.getHorseId())
                    .map(Horse::getName).orElse(null);
            String jockeyName = rd.getJockeyId() != null
                    ? jockeyRepository.findByJockeyId(rd.getJockeyId())
                            .map(Jockey::getName).orElse(null)
                    : null;

            results.add(TrainerRaceResultResponseDto.RaceResultDto.builder()
                    .raceId(rd.getRaceId())
                    .raceName(raceName)
                    .resultNumber(rd.getResultNumber())
                    .horseId(rd.getHorseId())
                    .horseName(horseName)
                    .jockeyId(rd.getJockeyId())
                    .jockeyName(jockeyName)
                    .resultTime(rd.getResultTime())
                    .prizeMoney(rd.getPrizeMoney())
                    .build());
        }

        // 5. Trả về DTO kết quả
        return TrainerRaceResultResponseDto.builder()
                .trainerId(trainer.getTrainerId())
                .trainerName(trainer.getName())
                .raceResults(results)
                .totalElements(raceDetailPage.getTotalElements())
                .totalPages(raceDetailPage.getTotalPages())
                .build();
    }

    /**
     * Lấy lịch sử thi đấu và tính tỷ lệ chiến thắng (Win Rate) của Huấn luyện viên.
     */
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

        int firstPlaces = 0, secondPlaces = 0, thirdPlaces = 0;
        List<TrainerHistoryResponseDto.HistoryRecordDto> historyRecords = new ArrayList<>();

        for (RaceDetail rd : raceDetailPage.getContent()) {
            if (rd.getResultNumber() != null) {
                if (rd.getResultNumber() == 1) firstPlaces++;
                else if (rd.getResultNumber() == 2) secondPlaces++;
                else if (rd.getResultNumber() == 3) thirdPlaces++;
            }

            String raceName = raceRepository.findByRaceId(rd.getRaceId())
                    .map(Race::getName).orElse(null);
            Race race = raceRepository.findByRaceId(rd.getRaceId()).orElse(null);
            String horseName = horseRepository.findByHorseId(rd.getHorseId())
                    .map(Horse::getName).orElse(null);

            historyRecords.add(TrainerHistoryResponseDto.HistoryRecordDto.builder()
                    .raceId(rd.getRaceId())
                    .raceName(raceName)
                    .raceDate(race != null && race.getStartTime() != null
                            ? race.getStartTime().toLocalDate() : null)
                    .horseId(rd.getHorseId())
                    .horseName(horseName)
                    .resultNumber(rd.getResultNumber())
                    .prizeMoney(rd.getPrizeMoney())
                    .build());
        }

        // Tính tỷ lệ thắng
        int totalRaces = (int) raceDetailPage.getTotalElements();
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

