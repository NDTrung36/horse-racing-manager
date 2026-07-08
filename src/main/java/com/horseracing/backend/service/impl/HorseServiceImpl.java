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
import java.util.Optional;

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

        Page<RaceDetail> raceDetailPage = raceDetailRepository
                .findByHorseId(request.getHorseId(), pageable);

        int firstPlaces = 0, secondPlaces = 0, thirdPlaces = 0;
        double totalEarnings = 0.0;
        List<HorseHistoryResponseDto.HorseHistoryRecordDto> records = new ArrayList<>();

        for (RaceDetail rd : raceDetailPage.getContent()) {
            if (rd.getResultNumber() != null) {
                if (rd.getResultNumber() == 1) firstPlaces++;
                else if (rd.getResultNumber() == 2) secondPlaces++;
                else if (rd.getResultNumber() == 3) thirdPlaces++;
            }

            // Parse prizeMoney an toàn — bỏ qua ký tự không phải số
            if (rd.getPrizeMoney() != null) {
                try {
                    String cleaned = rd.getPrizeMoney().replaceAll("[^0-9.]", "");
                    if (!cleaned.isEmpty()) {
                        totalEarnings += Double.parseDouble(cleaned);
                    }
                } catch (NumberFormatException e) {
                    log.warn("Không thể parse prizeMoney: {} cho raceId={}, horseId={}",
                            rd.getPrizeMoney(), rd.getRaceId(), rd.getHorseId());
                }
            }

            Race race = raceRepository.findByRaceId(rd.getRaceId()).orElse(null);
            String jockeyName = rd.getJockeyId() != null
                    ? jockeyRepository.findByJockeyId(rd.getJockeyId())
                            .map(Jockey::getName).orElse(null)
                    : null;

            records.add(HorseHistoryResponseDto.HorseHistoryRecordDto.builder()
                    .raceId(rd.getRaceId())
                    .raceName(race != null ? race.getName() : null)
                    .raceDate(race != null && race.getStartTime() != null
                            ? race.getStartTime().toLocalDate() : null)
                    .resultNumber(rd.getResultNumber())
                    .horseNumber(rd.getHorseNumber())
                    .jockeyId(rd.getJockeyId())
                    .jockeyName(jockeyName)
                    .weight(rd.getWeight())
                    .resultTime(rd.getResultTime())
                    .prizeMoney(rd.getPrizeMoney())
                    .build());
        }

        return HorseHistoryResponseDto.builder()
                .horseId(horse.getHorseId())
                .horseName(horse.getName())
                .totalRuns((int) raceDetailPage.getTotalElements())
                .firstPlaces(firstPlaces)
                .secondPlaces(secondPlaces)
                .thirdPlaces(thirdPlaces)
                .totalEarnings(totalEarnings)
                .historyRecords(records)
                .build();
    }
}
