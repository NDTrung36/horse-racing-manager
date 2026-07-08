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

@Service
@RequiredArgsConstructor
public class RaceServiceImpl implements RaceService {

    private final RaceRepository raceRepository;
    private final RaceMapper raceMapper;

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
     * Tìm kiếm race với các filter optional.
     * Nếu areaType được truyền → dùng query có lọc areaType.
     * Các field name/level/direction null → thay bằng empty string (Contains sẽ match all).
     */
    @Override
    @Transactional(readOnly = true)
    public RaceListResponseDto listRaces(RaceListRequestDto request) {
        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        Pageable pageable = PageRequest.of(page, size);

        String name = request.getName() != null ? request.getName() : "";
        String level = request.getLevel() != null ? request.getLevel() : "";
        String direction = request.getDirection() != null ? request.getDirection() : "";

        Page<Race> racePage;
        if (request.getAreaType() != null) {
            racePage = raceRepository
                    .findByNameContainingAndLevelContainingAndAreaTypeAndDirectionContaining(
                            name, level, request.getAreaType(), direction, pageable);
        } else {
            racePage = raceRepository
                    .findByNameContainingAndLevelContainingAndDirectionContaining(
                            name, level, direction, pageable);
        }

        List<com.horseracing.backend.dto.web.RaceResponseDto> races = racePage.getContent()
                .stream()
                .map(raceMapper::toWebResponseDto)
                .collect(Collectors.toList());

        return RaceListResponseDto.builder()
                .races(races)
                .totalElements(racePage.getTotalElements())
                .totalPages(racePage.getTotalPages())
                .build();
    }
}
