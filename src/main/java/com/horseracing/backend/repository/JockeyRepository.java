package com.horseracing.backend.repository;

import com.horseracing.backend.entity.Jockey;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JockeyRepository extends JpaRepository<Jockey, Long> {

    // Phase 1
    Optional<Jockey> findByJockeyId(String jockeyId);

    // Phase 2 — tìm kiếm tên + nơi sinh (cả 2 đều optional, dùng contains)
    Page<Jockey> findByNameContainingAndBirthPlaceContaining(
            String name, String birthPlace, Pageable pageable);

    // Phase 3 — batch fetch để tránh N+1 query
    List<Jockey> findByJockeyIdIn(List<String> jockeyIds);
}
