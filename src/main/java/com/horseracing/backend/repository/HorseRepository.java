package com.horseracing.backend.repository;

import com.horseracing.backend.entity.Horse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HorseRepository extends JpaRepository<Horse, Long> {

    // Phase 1
    Optional<Horse> findByHorseId(String horseId);

    // Phase 2 — tìm tất cả horse theo ownerId (dùng cho Owner race-result/history)
    List<Horse> findByOwnerId(String ownerId);

    // Phase 3 — batch fetch để tránh N+1 query
    List<Horse> findByHorseIdIn(List<String> horseIds);
}
