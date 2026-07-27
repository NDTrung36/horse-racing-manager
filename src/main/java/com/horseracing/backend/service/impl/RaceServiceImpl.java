package com.horseracing.backend.service.impl;

import com.horseracing.backend.dto.app.RaceResponseDto;
import com.horseracing.backend.dto.app.RaceSaveRequestDto;
import com.horseracing.backend.dto.web.RaceListRequestDto;
import com.horseracing.backend.dto.web.RaceListResponseDto;
import com.horseracing.backend.entity.Race;
import com.horseracing.backend.exception.ResourceNotFoundException;
import com.horseracing.backend.mapper.RaceMapper;
import com.horseracing.backend.repository.RaceRepository;
import com.horseracing.backend.service.RaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Lớp triển khai nghiệp vụ cho Trận đua (Race).
 */
@Service
@RequiredArgsConstructor
public class RaceServiceImpl implements RaceService {

    private final RaceRepository raceRepository;
    private final RaceMapper raceMapper;

    /**
     * Thêm mới hoặc cập nhật Trận đua (Upsert).
     */
    @Override
    @Transactional
    public RaceResponseDto save(RaceSaveRequestDto dto) {
        Optional<Race> existing = raceRepository.findByRaceId(dto.getRaceId());

        Race race;
        if (existing.isPresent()) {
            race = existing.get();
            raceMapper.updateEntityFromDto(race, dto);
        } else {
            race = raceMapper.toEntity(dto);
            race.setCreatedAt(LocalDateTime.now());
        }

        race = raceRepository.save(race);
        return raceMapper.toAppResponseDto(race);
    }

    /**
     * Tìm kiếm và lọc danh sách Trận đua theo nhiều điều kiện optional.
     * Thuật toán:
     *   - Nếu các trường String (name, level, direction) là null -> gán thành xâu rỗng "" (khi SQL LIKE '%""%' sẽ khớp tất cả).
     *   - Nếu areaType có giá trị -> Gọi phương thức tìm kiếm có lọc areaType.
     *   - Nếu areaType null -> Gọi phương thức tìm kiếm không lọc areaType.
     */
    @Override
    @Transactional(readOnly = true)
    public RaceListResponseDto listRaces(RaceListRequestDto request) {
        // Phân trang
        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        Pageable pageable = PageRequest.of(page, size);

        // Chuẩn hóa chuỗi tìm kiếm tránh lỗi NullPointer
        String name = request.getName() != null ? request.getName() : "";
        String level = request.getLevel() != null ? request.getLevel() : "";
        String direction = request.getDirection() != null ? request.getDirection() : "";

        Page<Race> racePage;
        if (request.getAreaType() != null) {
            // Lọc bao gồm cả areaType
            racePage = raceRepository
                    .findByNameContainingAndLevelContainingAndAreaTypeAndDirectionContaining(
                            name, level, request.getAreaType(), direction, pageable);
        } else {
            // Lọc không bao gồm areaType
            racePage = raceRepository
                    .findByNameContainingAndLevelContainingAndDirectionContaining(
                            name, level, direction, pageable);
        }

        // Chuyển danh sách Entity sang DTO
        List<com.horseracing.backend.dto.web.RaceResponseDto> races = racePage.getContent()
                .stream()
                .map(raceMapper::toWebResponseDto)
                .collect(Collectors.toList());

        // Đóng gói DTO trả về kết quả
        return RaceListResponseDto.builder()
                .races(races)
                .totalElements(racePage.getTotalElements())
                .totalPages(racePage.getTotalPages())
                .build();
    }
}

