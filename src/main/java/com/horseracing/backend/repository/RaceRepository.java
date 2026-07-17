package com.horseracing.backend.repository;

import com.horseracing.backend.entity.Race;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RaceRepository extends JpaRepository<Race, Long> {

    // Phase 1
    Optional<Race> findByRaceId(String raceId);

    // Phase 2 — tìm kiếm động với các filter optional
    // Dùng Contains thay Specification để tránh phụ thuộc thêm
    Page<Race> findByNameContainingAndLevelContainingAndDirectionContaining(
            String name, String level, String direction, Pageable pageable);

    Page<Race> findByNameContainingAndLevelContainingAndAreaTypeAndDirectionContaining(
            String name, String level, Integer areaType, String direction, Pageable pageable);

    // Phase 3 — batch fetch để tránh N+1 query
    List<Race> findByRaceIdIn(List<String> raceIds);
}
