package com.horseracing.backend.repository;

import com.horseracing.backend.entity.RaceDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RaceDetailRepository extends JpaRepository<RaceDetail, Long> {

    // Phase 1 — giữ nguyên
    List<RaceDetail> findByRaceId(String raceId);

    Optional<RaceDetail> findByRaceIdAndHorseId(String raceId, String horseId);

    // Phase 2 — bổ sung cho Web API phân trang
    Page<RaceDetail> findByRaceId(String raceId, Pageable pageable);

    Page<RaceDetail> findByTrainerId(String trainerId, Pageable pageable);

    Page<RaceDetail> findByHorseId(String horseId, Pageable pageable);

    Page<RaceDetail> findByJockeyId(String jockeyId, Pageable pageable);

    Page<RaceDetail> findByHorseIdIn(List<String> horseIds, Pageable pageable);
}
