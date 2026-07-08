package com.horseracing.backend.service.impl;

import com.horseracing.backend.dto.app.RaceDetailResponseDto;
import com.horseracing.backend.dto.app.RaceDetailSaveRequestDto;
import com.horseracing.backend.dto.web.RaceDetailListRequestDto;
import com.horseracing.backend.dto.web.RaceDetailListResponseDto;
import com.horseracing.backend.entity.Horse;
import com.horseracing.backend.entity.Jockey;
import com.horseracing.backend.entity.RaceDetail;
import com.horseracing.backend.entity.Trainer;
import com.horseracing.backend.exception.DependencyNotFoundException;
import com.horseracing.backend.mapper.RaceDetailMapper;
import com.horseracing.backend.repository.HorseRepository;
import com.horseracing.backend.repository.JockeyRepository;
import com.horseracing.backend.repository.RaceDetailRepository;
import com.horseracing.backend.repository.RaceRepository;
import com.horseracing.backend.repository.TrainerRepository;
import com.horseracing.backend.service.RaceDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

        List<RaceDetailListResponseDto.RaceDetailDto> details = new ArrayList<>();
        for (RaceDetail rd : raceDetailPage.getContent()) {
            // Bắt đầu từ mapper — các trường có trực tiếp trong entity
            RaceDetailListResponseDto.RaceDetailDto dto = raceDetailMapper.toWebResponseDto(rd);

            // Lookup tên — mapper không tự làm được vì là join thủ công
            String horseName = horseRepository.findByHorseId(rd.getHorseId())
                    .map(Horse::getName).orElse(null);
            String jockeyName = rd.getJockeyId() != null
                    ? jockeyRepository.findByJockeyId(rd.getJockeyId())
                            .map(Jockey::getName).orElse(null)
                    : null;
            String trainerName = rd.getTrainerId() != null
                    ? trainerRepository.findByTrainerId(rd.getTrainerId())
                            .map(Trainer::getName).orElse(null)
                    : null;

            dto.setHorseName(horseName);
            dto.setJockeyName(jockeyName);
            dto.setTrainerName(trainerName);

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
