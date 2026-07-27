package com.horseracing.backend.repository;

import com.horseracing.backend.entity.Breeder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository // Spring Data JPA tạo implementation
public interface BreederRepository extends JpaRepository<Breeder, Long> {
    Optional<Breeder> findByBreederId(String breederId);
}
