package com.horseracing.backend.service.impl;

import com.horseracing.backend.dto.app.HorseResponseDto;
import com.horseracing.backend.dto.app.HorseSaveRequestDto;
import com.horseracing.backend.dto.web.HorseHistoryRequestDto;
import com.horseracing.backend.dto.web.HorseHistoryResponseDto;
import com.horseracing.backend.entity.Horse;
import com.horseracing.backend.entity.Jockey;
import com.horseracing.backend.entity.Race;
import com.horseracing.backend.entity.RaceDetail;
import com.horseracing.backend.exception.ResourceNotFoundException;
import com.horseracing.backend.mapper.HorseMapper;
import com.horseracing.backend.repository.HorseRepository;
import com.horseracing.backend.repository.JockeyRepository;
import com.horseracing.backend.repository.RaceDetailRepository;
import com.horseracing.backend.repository.RaceRepository;
import com.horseracing.backend.service.HorseService;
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
public class HorseServiceImpl implements HorseService {

    private final HorseRepository horseRepository;
    private final HorseMapper horseMapper;
    private final RaceDetailRepository raceDetailRepository;
    private final RaceRepository raceRepository;
    private final JockeyRepository jockeyRepository;

    @Override
    @Transactional
    public HorseResponseDto save(HorseSaveRequestDto dto) {
        Optional<Horse> existing = horseRepository.findByHorseId(dto.getHorseId());

        Horse horse;
        if (existing.isPresent()) {
            horse = existing.get();
            horseMapper.updateEntityFromDto(horse, dto);
        } else {
            horse = horseMapper.toEntity(dto);
            horse.setCreatedAt(LocalDateTime.now());
        }

        horse = horseRepository.save(horse);
        return horseMapper.toAppResponseDto(horse);
    }

    @Override
    @Transactional(readOnly = true)
    public com.horseracing.backend.dto.web.HorseResponseDto findByHorseId(String horseId) {
        Horse horse = horseRepository.findByHorseId(horseId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Horse không tồn tại với horseId: " + horseId));
        return horseMapper.toWebResponseDto(horse);
    }

    @Override
    @Transactional(readOnly = true)
    public HorseHistoryResponseDto getHorseHistory(HorseHistoryRequestDto request) {
        Horse horse = horseRepository.findByHorseId(request.getHorseId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Horse không tồn tại với horseId: " + request.getHorseId()));

        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 20;
        Pageable pageable = PageRequest.of(page, size);

        // Lấy dữ liệu phân trang cho danh sách record hiển thị
        Page<RaceDetail> raceDetailPage = raceDetailRepository
                .findByHorseId(request.getHorseId(), pageable);

        // === FIX N+1: Batch fetch Race và Jockey ===
        List<RaceDetail> content = raceDetailPage.getContent();

        // Gom tất cả raceId và jockeyId cần tra cứu
        Set<String> raceIds = content.stream()
                .map(RaceDetail::getRaceId)
                .collect(Collectors.toSet());

        Set<String> jockeyIds = content.stream()
                .map(RaceDetail::getJockeyId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());

        // Batch fetch 1 lần duy nhất cho mỗi loại entity
        Map<String, Race> raceMap = raceIds.isEmpty()
                ? Map.of() // return map rỗng
                : raceRepository.findByRaceIdIn(new ArrayList<>(raceIds)).stream()
                        .collect(Collectors.toMap(Race::getRaceId, Function.identity())); //Function.identity(): race -> race)

        Map<String, Jockey> jockeyMap = jockeyIds.isEmpty()
                ? Map.of()
                : jockeyRepository.findByJockeyIdIn(new ArrayList<>(jockeyIds)).stream()
                        .collect(Collectors.toMap(Jockey::getJockeyId, Function.identity()));

        // Build danh sách record DTO — chỉ dùng map.get(), không gọi DB trong vòng lặp
        List<HorseHistoryResponseDto.HorseHistoryRecordDto> records = new ArrayList<>();
        for (RaceDetail rd : content) {
            Race race = raceMap.get(rd.getRaceId());
            Jockey jockey = rd.getJockeyId() != null ? jockeyMap.get(rd.getJockeyId()) : null;

            records.add(HorseHistoryResponseDto.HorseHistoryRecordDto.builder()
                    .raceId(rd.getRaceId())
                    .raceName(race != null ? race.getName() : null)
                    .raceDate(race != null && race.getStartTime() != null
                            ? race.getStartTime().toLocalDate() : null)
                    .resultNumber(rd.getResultNumber())
                    .horseNumber(rd.getHorseNumber())
                    .jockeyId(rd.getJockeyId())
                    .jockeyName(jockey != null ? jockey.getName() : null)
                    .weight(rd.getWeight())
                    .resultTime(rd.getResultTime())
                    .prizeMoney(rd.getPrizeMoney())
                    .build());
        }

        // === FIX LOGIC THỐNG KÊ: Dùng aggregate query tính trên TOÀN BỘ dữ liệu ===
        Object[] placements = raceDetailRepository.countPlacementsByHorseId(request.getHorseId());
        int firstPlaces = ((Number) placements[0]).intValue();
        int secondPlaces = ((Number) placements[1]).intValue();
        int thirdPlaces = ((Number) placements[2]).intValue();

        Double totalEarnings = raceDetailRepository.sumPrizeMoneyByHorseId(request.getHorseId());

        return HorseHistoryResponseDto.builder()
                .horseId(horse.getHorseId())
                .horseName(horse.getName())
                .totalRuns((int) raceDetailPage.getTotalElements())
                .firstPlaces(firstPlaces)
                .secondPlaces(secondPlaces)
                .thirdPlaces(thirdPlaces)
                .totalEarnings(totalEarnings != null ? totalEarnings : 0.0)
                .historyRecords(records)
                .build();
    }
}
