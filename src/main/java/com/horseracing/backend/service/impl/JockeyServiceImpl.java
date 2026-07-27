package com.horseracing.backend.service.impl;

import com.horseracing.backend.dto.app.JockeyResponseDto;
import com.horseracing.backend.dto.app.JockeySaveRequestDto;
import com.horseracing.backend.dto.web.JockeyHistoryRequestDto;
import com.horseracing.backend.dto.web.JockeyHistoryResponseDto;
import com.horseracing.backend.dto.web.JockeySearchRequestDto;
import com.horseracing.backend.dto.web.JockeySearchResponseDto;
import com.horseracing.backend.entity.Horse;
import com.horseracing.backend.entity.Jockey;
import com.horseracing.backend.entity.Race;
import com.horseracing.backend.entity.RaceDetail;
import com.horseracing.backend.exception.ResourceNotFoundException;
import com.horseracing.backend.mapper.JockeyMapper;
import com.horseracing.backend.repository.HorseRepository;
import com.horseracing.backend.repository.JockeyRepository;
import com.horseracing.backend.repository.RaceDetailRepository;
import com.horseracing.backend.repository.RaceRepository;
import com.horseracing.backend.service.JockeyService;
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

/**
 * Triển khai nghiệp vụ cho Kỵ sĩ (Jockey).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JockeyServiceImpl implements JockeyService {

    private final JockeyRepository jockeyRepository;
    private final JockeyMapper jockeyMapper;
    private final RaceDetailRepository raceDetailRepository;
    private final RaceRepository raceRepository;
    private final HorseRepository horseRepository;

    /**
     * Thêm mới hoặc cập nhật thông tin Kỵ sĩ (Upsert).
     */
    @Override
    @Transactional
    public JockeyResponseDto save(JockeySaveRequestDto dto) {
        // 1. Kiểm tra xem kỵ sĩ đã tồn tại chưa qua jockeyId
        Optional<Jockey> existing = jockeyRepository.findByJockeyId(dto.getJockeyId());

        Jockey jockey;
        if (existing.isPresent()) {
            // Nếu đã tồn tại -> Cập nhật thông tin
            jockey = existing.get();
            jockeyMapper.updateEntityFromDto(jockey, dto);
        } else {
            // Nếu chưa -> Tạo mới và thiết lập thời gian tạo
            jockey = jockeyMapper.toEntity(dto);
            jockey.setCreatedAt(LocalDateTime.now());
        }

        // 2. Lưu vào DB
        jockey = jockeyRepository.save(jockey);

        // 3. Trả về DTO ứng dụng
        return jockeyMapper.toAppResponseDto(jockey);
    }

    /**
     * Tìm thông tin Kỵ sĩ theo mã jockeyId.
     */
    @Override
    @Transactional(readOnly = true)
    public com.horseracing.backend.dto.web.JockeyResponseDto findByJockeyId(String jockeyId) {
        Jockey jockey = jockeyRepository.findByJockeyId(jockeyId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Jockey không tồn tại với jockeyId: " + jockeyId));
        return jockeyMapper.toWebResponseDto(jockey);
    }

    /**
     * Tìm kiếm danh sách Kỵ sĩ theo tên và nơi sinh (có phân trang).
     */
    @Override
    @Transactional(readOnly = true)
    public JockeySearchResponseDto searchJockeys(JockeySearchRequestDto request) {
        // 1. Thiết lập tham số phân trang
        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        Pageable pageable = PageRequest.of(page, size);

        // 2. Xử lý các từ khóa tìm kiếm (Tránh lỗi NullPointerException khi gọi phương thức repository)
        String name = request.getName() != null ? request.getName() : "";
        String birthPlace = request.getBirthPlace() != null ? request.getBirthPlace() : "";

        // 3. Thực hiện truy vấn tìm kiếm trong DB
        Page<Jockey> jockeyPage = jockeyRepository
                .findByNameContainingAndBirthPlaceContaining(name, birthPlace, pageable);

        // 4. Ánh xạ danh sách Entity sang danh sách DTO
        List<com.horseracing.backend.dto.web.JockeyResponseDto> jockeys = jockeyPage.getContent()
                .stream()
                .map(jockeyMapper::toWebResponseDto)
                .collect(Collectors.toList());

        // 5. Đóng gói kết quả trả về kèm thông tin phân trang
        return JockeySearchResponseDto.builder()
                .jockeys(jockeys)
                .totalElements(jockeyPage.getTotalElements())
                .totalPages(jockeyPage.getTotalPages())
                .build();
    }

    /**
     * Lấy lịch sử thi đấu và tính tỷ lệ chiến thắng (Win Rate) của Kỵ sĩ.
     */
    @Override
    @Transactional(readOnly = true)
    public JockeyHistoryResponseDto getJockeyHistory(JockeyHistoryRequestDto request) {
        // 1. Kiểm tra tồn tại kỵ sĩ
        Jockey jockey = jockeyRepository.findByJockeyId(request.getJockeyId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Jockey không tồn tại với jockeyId: " + request.getJockeyId()));

        // 2. Phân trang
        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        Pageable pageable = PageRequest.of(page, size);

        // 3. Tìm tất cả chi tiết giải đua kỵ sĩ này tham gia
        Page<RaceDetail> raceDetailPage = raceDetailRepository
                .findByJockeyId(request.getJockeyId(), pageable);

        int firstPlaces = 0, secondPlaces = 0, thirdPlaces = 0;
        List<JockeyHistoryResponseDto.JockeyHistoryRecordDto> records = new ArrayList<>();

        // 4. Lặp qua các trận đua để đếm vị trí xếp hạng và lấy thông tin tên giải đua, tên ngựa
        for (RaceDetail rd : raceDetailPage.getContent()) {
            if (rd.getResultNumber() != null) {
                if (rd.getResultNumber() == 1) firstPlaces++;
                else if (rd.getResultNumber() == 2) secondPlaces++;
                else if (rd.getResultNumber() == 3) thirdPlaces++;
            }

            Race race = raceRepository.findByRaceId(rd.getRaceId()).orElse(null);
            String horseName = horseRepository.findByHorseId(rd.getHorseId())
                    .map(Horse::getName).orElse(null);

            records.add(JockeyHistoryResponseDto.JockeyHistoryRecordDto.builder()
                    .raceId(rd.getRaceId())
                    .raceName(race != null ? race.getName() : null)
                    .raceDate(race != null && race.getStartTime() != null
                            ? race.getStartTime().toLocalDate() : null)
                    .horseId(rd.getHorseId())
                    .horseName(horseName)
                    .resultNumber(rd.getResultNumber())
                    .weight(rd.getWeight())
                    .resultTime(rd.getResultTime())
                    .prizeMoney(rd.getPrizeMoney())
                    .build());
        }

        // 5. Tính toán Tỷ lệ thắng (Win Rate = Số lần về nhất / Tổng số trận đua)
        int totalRaces = (int) raceDetailPage.getTotalElements();
        double winRate = totalRaces > 0 ? (double) firstPlaces / totalRaces : 0.0;

        // 6. Đóng gói DTO kết quả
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

