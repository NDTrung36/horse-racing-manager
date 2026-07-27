package com.horseracing.backend.repository;

import com.horseracing.backend.entity.Trainer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TrainerRepository extends JpaRepository<Trainer, Long> {
    Optional<Trainer> findByTrainerId(String trainerId);

    // Phase 3 — batch fetch để tránh N+1 query
    List<Trainer> findByTrainerIdIn(List<String> trainerIds);
}
