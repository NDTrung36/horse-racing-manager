package com.horseracing.backend.service.impl;

import com.horseracing.backend.dto.app.RaceDetailResponseDto;
import com.horseracing.backend.dto.app.RaceDetailSaveRequestDto;
import com.horseracing.backend.dto.web.RaceDetailListRequestDto;
import com.horseracing.backend.dto.web.RaceDetailListResponseDto;
import com.horseracing.backend.entity.*;
import com.horseracing.backend.exception.DependencyNotFoundException;
import com.horseracing.backend.mapper.RaceDetailMapper;
import com.horseracing.backend.repository.*;
import com.horseracing.backend.service.RaceDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RaceDetailServiceImpl implements RaceDetailService {

    private final RaceDetailRepository raceDetailRepository;
    private final RaceDetailMapper raceDetailMapper;
    private final HorseRepository horseRepository;
    private final RaceRepository raceRepository;
    private final TrainerRepository trainerRepository;
    private final JockeyRepository jockeyRepository;

    /**
     * Upsert RaceDetail với validate dependency trước khi lưu.
     * Khoá tìm trùng: cặp (raceId, horseId).
     */
    @Override
    @Transactional
    public RaceDetailResponseDto save(RaceDetailSaveRequestDto dto) {
        // 1. Validate dependency bắt buộc: Horse phải tồn tại
        horseRepository.findByHorseId(dto.getHorseId())
                .orElseThrow(() -> new DependencyNotFoundException(
                        "Không thể lưu RaceDetail: Horse với horseId=" + dto.getHorseId()
                                + " chưa tồn tại trong hệ thống"));

        // 2. Validate dependency bắt buộc: Race phải tồn tại
        raceRepository.findByRaceId(dto.getRaceId())
                .orElseThrow(() -> new DependencyNotFoundException(
                        "Không thể lưu RaceDetail: Race với raceId=" + dto.getRaceId()
                                + " chưa tồn tại trong hệ thống"));

        // 3. Validate optional: Trainer (nếu được cung cấp)
        if (dto.getTrainerId() != null) {
            trainerRepository.findByTrainerId(dto.getTrainerId())
                    .orElseThrow(() -> new DependencyNotFoundException(
                            "Không thể lưu RaceDetail: Trainer với trainerId=" + dto.getTrainerId()
                                    + " chưa tồn tại trong hệ thống"));
        }

        // 4. Validate optional: Jockey (nếu được cung cấp)
        if (dto.getJockeyId() != null) {
            jockeyRepository.findByJockeyId(dto.getJockeyId())
                    .orElseThrow(() -> new DependencyNotFoundException(
                            "Không thể lưu RaceDetail: Jockey với jockeyId=" + dto.getJockeyId()
                                    + " chưa tồn tại trong hệ thống"));
        }

        // 5. Upsert — khoá là cặp (raceId, horseId)
        Optional<RaceDetail> existing = raceDetailRepository
                .findByRaceIdAndHorseId(dto.getRaceId(), dto.getHorseId());

        RaceDetail raceDetail;
        if (existing.isPresent()) {
            raceDetail = existing.get();
            raceDetailMapper.updateEntityFromDto(raceDetail, dto);
        } else {
            raceDetail = raceDetailMapper.toEntity(dto);
            raceDetail.setCreatedAt(LocalDateTime.now());
        }

        raceDetail = raceDetailRepository.save(raceDetail);
        return raceDetailMapper.toAppResponseDto(raceDetail);
    }

    @Override
    @Transactional(readOnly = true)
    public RaceDetailListResponseDto listRaceDetails(RaceDetailListRequestDto request) {
        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        Pageable pageable = PageRequest.of(page, size);

        Page<RaceDetail> raceDetailPage = raceDetailRepository
                .findByRaceId(request.getRaceId(), pageable);

        // === FIX N+1: Batch fetch Horse, Jockey, Trainer ===
        List<RaceDetail> content = raceDetailPage.getContent();

        Set<String> horseIds = content.stream().map(RaceDetail::getHorseId).collect(Collectors.toSet());
        Set<String> jockeyIds = content.stream().map(RaceDetail::getJockeyId)
                .filter(id -> id != null).collect(Collectors.toSet());
        Set<String> trainerIds = content.stream().map(RaceDetail::getTrainerId)
                .filter(id -> id != null).collect(Collectors.toSet());

        Map<String, Horse> horseMap = horseIds.isEmpty() ? Map.of()
                : horseRepository.findByHorseIdIn(new ArrayList<>(horseIds)).stream()
                        .collect(Collectors.toMap(Horse::getHorseId, Function.identity()));
        Map<String, Jockey> jockeyMap = jockeyIds.isEmpty() ? Map.of()
                : jockeyRepository.findByJockeyIdIn(new ArrayList<>(jockeyIds)).stream()
                        .collect(Collectors.toMap(Jockey::getJockeyId, Function.identity()));
        Map<String, Trainer> trainerMap = trainerIds.isEmpty() ? Map.of()
                : trainerRepository.findByTrainerIdIn(new ArrayList<>(trainerIds)).stream()
                        .collect(Collectors.toMap(Trainer::getTrainerId, Function.identity()));

        List<RaceDetailListResponseDto.RaceDetailDto> details = new ArrayList<>();
        for (RaceDetail rd : content) {
            // Bắt đầu từ mapper — các trường có trực tiếp trong entity
            RaceDetailListResponseDto.RaceDetailDto dto = raceDetailMapper.toWebResponseDto(rd);

            // Lookup tên từ batch-fetched map — không gọi DB trong vòng lặp nữa
            Horse horse = horseMap.get(rd.getHorseId());
            Jockey jockey = rd.getJockeyId() != null ? jockeyMap.get(rd.getJockeyId()) : null;
            Trainer trainer = rd.getTrainerId() != null ? trainerMap.get(rd.getTrainerId()) : null;

            dto.setHorseName(horse != null ? horse.getName() : null);
            dto.setJockeyName(jockey != null ? jockey.getName() : null);
            dto.setTrainerName(trainer != null ? trainer.getName() : null);

            details.add(dto);
        }

        return RaceDetailListResponseDto.builder()
                .raceId(request.getRaceId())
                .raceDetails(details)
                .totalElements(raceDetailPage.getTotalElements())
                .totalPages(raceDetailPage.getTotalPages())
                .build();
    }
}
