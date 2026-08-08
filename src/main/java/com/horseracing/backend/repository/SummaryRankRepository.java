// com/horseracing/backend/repository/SummaryRankRepository.java
package com.horseracing.backend.repository;

import com.horseracing.backend.entity.SummaryRank;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SummaryRankRepository extends JpaRepository<SummaryRank, Long> {

    /**
     * Tìm summary rank theo loại entity (horse/jockey/trainer/owner).
     */
    Optional<SummaryRank> findByType(String type);

    /**
     * Xoá toàn bộ bản ghi — đặt tên khác deleteAllRecords() để tránh xung đột
     * với JpaRepository.deleteAll() vốn dùng select-then-delete.
     */
    @Modifying
    @Query("DELETE FROM SummaryRank")
    void deleteAllRecords();
}
