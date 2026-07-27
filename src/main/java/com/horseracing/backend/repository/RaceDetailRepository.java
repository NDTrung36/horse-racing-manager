package com.horseracing.backend.repository;

import com.horseracing.backend.entity.RaceDetail;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    // ==========================================================================
    // Phase 3 — Aggregate queries để tính thống kê trên TOÀN BỘ dữ liệu
    //           (không bị giới hạn bởi Pageable)
    // ==========================================================================

    /**
     * Thống kê cho Horse: đếm first/second/third places.
     * Trả về Object[] = {countFirst(Long), countSecond(Long), countThird(Long)}
     */
    @Query("SELECT " +
           "COALESCE(SUM(CASE WHEN rd.resultNumber = 1 THEN 1 ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN rd.resultNumber = 2 THEN 1 ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN rd.resultNumber = 3 THEN 1 ELSE 0 END), 0) " +
           "FROM RaceDetail rd WHERE rd.horseId = :horseId")
    Object[] countPlacementsByHorseId(@Param("horseId") String horseId);

    /**
     * Tổng tiền thưởng cho Horse (prizeMoney là String, xử lý ở Service).
     * Dùng native query vì JPQL không hỗ trợ REPLACE trên String → numeric conversion.
     */
    @Query(value = "SELECT COALESCE(SUM(CAST(REPLACE(REPLACE(prize_money, ',', ''), ' ', '') AS DECIMAL(15,2))), 0) " +
                   "FROM race_detail WHERE horse_id = :horseId AND prize_money IS NOT NULL AND prize_money != ''",
           nativeQuery = true)
    Double sumPrizeMoneyByHorseId(@Param("horseId") String horseId);

    /**
     * Thống kê cho Trainer: đếm first/second/third places.
     */
    @Query("SELECT " +
           "COALESCE(SUM(CASE WHEN rd.resultNumber = 1 THEN 1 ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN rd.resultNumber = 2 THEN 1 ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN rd.resultNumber = 3 THEN 1 ELSE 0 END), 0) " +
           "FROM RaceDetail rd WHERE rd.trainerId = :trainerId")
    Object[] countPlacementsByTrainerId(@Param("trainerId") String trainerId);

    /**
     * Thống kê cho Jockey: đếm first/second/third places.
     */
    @Query("SELECT " +
           "COALESCE(SUM(CASE WHEN rd.resultNumber = 1 THEN 1 ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN rd.resultNumber = 2 THEN 1 ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN rd.resultNumber = 3 THEN 1 ELSE 0 END), 0) " +
           "FROM RaceDetail rd WHERE rd.jockeyId = :jockeyId")
    Object[] countPlacementsByJockeyId(@Param("jockeyId") String jockeyId);

    /**
     * Thống kê cho Owner (qua danh sách horseId): đếm first/second/third places.
     */
    @Query("SELECT " +
           "COALESCE(SUM(CASE WHEN rd.resultNumber = 1 THEN 1 ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN rd.resultNumber = 2 THEN 1 ELSE 0 END), 0), " +
           "COALESCE(SUM(CASE WHEN rd.resultNumber = 3 THEN 1 ELSE 0 END), 0) " +
           "FROM RaceDetail rd WHERE rd.horseId IN :horseIds")
    Object[] countPlacementsByHorseIdIn(@Param("horseIds") List<String> horseIds);
}

