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

/**
 * Lớp triển khai nghiệp vụ cho Chi tiết trận đua (RaceDetail).
 */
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
     * Upsert RaceDetail với việc Validate các đối tượng liên quan (Dependencies) trước khi lưu.
     * Khóa chính logic để xác định bản ghi trùng: Cặp (raceId, horseId).
     */
    @Override
    @Transactional
    public RaceDetailResponseDto save(RaceDetailSaveRequestDto dto) {
        // 1. Kiểm tra ràng buộc bắt buộc: Horse phải tồn tại trong DB
        horseRepository.findByHorseId(dto.getHorseId())
                .orElseThrow(() -> new DependencyNotFoundException(
                        "Không thể lưu RaceDetail: Horse với horseId=" + dto.getHorseId()
                                + " chưa tồn tại trong hệ thống"));

        // 2. Kiểm tra ràng buộc bắt buộc: Race (Trận đua) phải tồn tại trong DB
        raceRepository.findByRaceId(dto.getRaceId())
                .orElseThrow(() -> new DependencyNotFoundException(
                        "Không thể lưu RaceDetail: Race với raceId=" + dto.getRaceId()
                                + " chưa tồn tại trong hệ thống"));

        // 3. Kiểm tra ràng buộc không bắt buộc (Optional): Trainer (Huấn luyện viên) nếu có truyền lên
        if (dto.getTrainerId() != null) {
            trainerRepository.findByTrainerId(dto.getTrainerId())
                    .orElseThrow(() -> new DependencyNotFoundException(
                            "Không thể lưu RaceDetail: Trainer với trainerId=" + dto.getTrainerId()
                                    + " chưa tồn tại trong hệ thống"));
        }

        // 4. Kiểm tra ràng buộc không bắt buộc (Optional): Jockey (Kỵ sĩ) nếu có truyền lên
        if (dto.getJockeyId() != null) {
            jockeyRepository.findByJockeyId(dto.getJockeyId())
                    .orElseThrow(() -> new DependencyNotFoundException(
                            "Không thể lưu RaceDetail: Jockey với jockeyId=" + dto.getJockeyId()
                                    + " chưa tồn tại trong hệ thống"));
        }

        // 5. Thực hiện Upsert theo cặp (raceId, horseId)
        Optional<RaceDetail> existing = raceDetailRepository
                .findByRaceIdAndHorseId(dto.getRaceId(), dto.getHorseId());

        RaceDetail raceDetail;
        if (existing.isPresent()) {
            // Đã có bản ghi thi đấu của con ngựa này trong giải đua -> Update
            raceDetail = existing.get();
            raceDetailMapper.updateEntityFromDto(raceDetail, dto);
        } else {
            // Chưa có -> Tạo mới
            raceDetail = raceDetailMapper.toEntity(dto);
            raceDetail.setCreatedAt(LocalDateTime.now());
        }

        // 6. Lưu bản ghi
        raceDetail = raceDetailRepository.save(raceDetail);
        return raceDetailMapper.toAppResponseDto(raceDetail);
    }

    /**
     * Lấy danh sách kết quả thi đấu chi tiết trong một trận đua.
     */
    @Override
    @Transactional(readOnly = true)
    public RaceDetailListResponseDto listRaceDetails(RaceDetailListRequestDto request) {
        // Phân trang
        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        Pageable pageable = PageRequest.of(page, size);

        // Lấy dữ liệu chi tiết các con ngựa tham gia trận đua
        Page<RaceDetail> raceDetailPage = raceDetailRepository
                .findByRaceId(request.getRaceId(), pageable);

        List<RaceDetailListResponseDto.RaceDetailDto> details = new ArrayList<>();
        for (RaceDetail rd : raceDetailPage.getContent()) {
            // Ánh xạ các thông tin sẵn có trong Entity sang DTO
            RaceDetailListResponseDto.RaceDetailDto dto = raceDetailMapper.toWebResponseDto(rd);

            // Tra cứu tên con ngựa, tên kỵ sĩ, tên HLV dựa vào ID (Join thủ công trên code)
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

            // Gán tên vào DTO kết quả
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

