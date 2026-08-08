// com/horseracing/backend/repository/SummaryResultYearRepository.java
package com.horseracing.backend.repository;

import com.horseracing.backend.entity.SummaryResultYear;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SummaryResultYearRepository extends JpaRepository<SummaryResultYear, Long> {

    /**
     * Tìm record đã tồn tại theo unique key để upsert.
     */
    Optional<SummaryResultYear> findByDefineIdAndDefineTypeAndYearNumAndAreaType(
            String defineId, Integer defineType, Integer yearNum, Integer areaType);

    /**
     * Tìm tất cả records theo defineId và defineType (dùng cho getResultYear).
     */
    List<SummaryResultYear> findByDefineIdAndDefineType(String defineId, Integer defineType);

    /**
     * Tìm records theo defineId, defineType và năm cụ thể.
     */
    List<SummaryResultYear> findByDefineIdAndDefineTypeAndYearNum(
            String defineId, Integer defineType, Integer yearNum);

    /**
     * Xoá toàn bộ bản ghi — đặt tên khác deleteAllRecords() để tránh xung đột
     * với JpaRepository.deleteAll() vốn dùng select-then-delete.
     */
    @Modifying
    @Query("DELETE FROM SummaryResultYear")
    void deleteAllRecords();

    // =========================================================================
    // Native aggregate queries — GROUP BY defineId + yearNum + areaType
    // Thứ tự cột trả về: [defineId, defineType, yearNum, areaType,
    //                     result1st, result2nd, result3rd, resultOther, totalTimeRace]
    // =========================================================================

    /**
     * Tổng hợp kết quả theo năm cho Horse (defineType = 1).
     */
    @Query(value = """
            SELECT
                rd.horse_id                                                         AS defineId,
                1                                                                   AS defineType,
                YEAR(r.start_time)                                                  AS yearNum,
                r.area_type                                                         AS areaType,
                SUM(CASE WHEN rd.result_number = 1 THEN 1 ELSE 0 END)              AS result1st,
                SUM(CASE WHEN rd.result_number = 2 THEN 1 ELSE 0 END)              AS result2nd,
                SUM(CASE WHEN rd.result_number = 3 THEN 1 ELSE 0 END)              AS result3rd,
                SUM(CASE WHEN rd.result_number > 3 OR rd.result_number IS NULL
                         THEN 1 ELSE 0 END)                                        AS resultOther,
                COUNT(*)                                                            AS totalTimeRace
            FROM race_detail rd
            JOIN race r ON r.race_id = rd.race_id
            WHERE rd.horse_id IS NOT NULL AND r.start_time IS NOT NULL
            GROUP BY rd.horse_id, YEAR(r.start_time), r.area_type
            """, nativeQuery = true)
    List<Object[]> aggregateForHorse();

    /**
     * Tổng hợp kết quả theo năm cho Jockey (defineType = 2).
     */
    @Query(value = """
            SELECT
                rd.jockey_id                                                        AS defineId,
                2                                                                   AS defineType,
                YEAR(r.start_time)                                                  AS yearNum,
                r.area_type                                                         AS areaType,
                SUM(CASE WHEN rd.result_number = 1 THEN 1 ELSE 0 END)              AS result1st,
                SUM(CASE WHEN rd.result_number = 2 THEN 1 ELSE 0 END)              AS result2nd,
                SUM(CASE WHEN rd.result_number = 3 THEN 1 ELSE 0 END)              AS result3rd,
                SUM(CASE WHEN rd.result_number > 3 OR rd.result_number IS NULL
                         THEN 1 ELSE 0 END)                                        AS resultOther,
                COUNT(*)                                                            AS totalTimeRace
            FROM race_detail rd
            JOIN race r ON r.race_id = rd.race_id
            WHERE rd.jockey_id IS NOT NULL AND r.start_time IS NOT NULL
            GROUP BY rd.jockey_id, YEAR(r.start_time), r.area_type
            """, nativeQuery = true)
    List<Object[]> aggregateForJockey();

    /**
     * Tổng hợp kết quả theo năm cho Trainer (defineType = 3).
     */
    @Query(value = """
            SELECT
                rd.trainer_id                                                       AS defineId,
                3                                                                   AS defineType,
                YEAR(r.start_time)                                                  AS yearNum,
                r.area_type                                                         AS areaType,
                SUM(CASE WHEN rd.result_number = 1 THEN 1 ELSE 0 END)              AS result1st,
                SUM(CASE WHEN rd.result_number = 2 THEN 1 ELSE 0 END)              AS result2nd,
                SUM(CASE WHEN rd.result_number = 3 THEN 1 ELSE 0 END)              AS result3rd,
                SUM(CASE WHEN rd.result_number > 3 OR rd.result_number IS NULL
                         THEN 1 ELSE 0 END)                                        AS resultOther,
                COUNT(*)                                                            AS totalTimeRace
            FROM race_detail rd
            JOIN race r ON r.race_id = rd.race_id
            WHERE rd.trainer_id IS NOT NULL AND r.start_time IS NOT NULL
            GROUP BY rd.trainer_id, YEAR(r.start_time), r.area_type
            """, nativeQuery = true)
    List<Object[]> aggregateForTrainer();

    /**
     * Tổng hợp kết quả theo năm cho Owner (defineType = 4).
     * race_detail không có owner_id trực tiếp → JOIN qua bảng horse.
     */
    @Query(value = """
            SELECT
                h.owner_id                                                          AS defineId,
                4                                                                   AS defineType,
                YEAR(r.start_time)                                                  AS yearNum,
                r.area_type                                                         AS areaType,
                SUM(CASE WHEN rd.result_number = 1 THEN 1 ELSE 0 END)              AS result1st,
                SUM(CASE WHEN rd.result_number = 2 THEN 1 ELSE 0 END)              AS result2nd,
                SUM(CASE WHEN rd.result_number = 3 THEN 1 ELSE 0 END)              AS result3rd,
                SUM(CASE WHEN rd.result_number > 3 OR rd.result_number IS NULL
                         THEN 1 ELSE 0 END)                                        AS resultOther,
                COUNT(*)                                                            AS totalTimeRace
            FROM race_detail rd
            JOIN race r ON r.race_id = rd.race_id
            JOIN horse h ON h.horse_id = rd.horse_id
            WHERE h.owner_id IS NOT NULL AND r.start_time IS NOT NULL
            GROUP BY h.owner_id, YEAR(r.start_time), r.area_type
            """, nativeQuery = true)
    List<Object[]> aggregateForOwner();

    /**
     * Tổng hợp winCount và thirdCount theo define_type — dùng để insert vào summary_rank.
     * Trả về: [type(String), winCount(Long), thirdCount(Long)]
     */
    @Query(value = """
            SELECT
                CASE define_type
                    WHEN 1 THEN 'horse'
                    WHEN 2 THEN 'jockey'
                    WHEN 3 THEN 'trainer'
                    WHEN 4 THEN 'owner'
                END                                        AS type,
                SUM(result_1st)                            AS winCount,
                SUM(result_1st + result_2nd + result_3rd) AS thirdCount
            FROM summary_result_year
            GROUP BY define_type
            """, nativeQuery = true)
    List<Object[]> aggregateSummaryRank();

    /**
     * Tính rank_of_year: xếp hạng của mỗi (defineId, defineType, yearNum)
     * dựa trên TỔNG result_1st gộp cả 2 area_type, trong phạm vi cùng define_type + year_num.
     * Dùng RANK() — 2 entity bằng result_1st sẽ có cùng rank, rank sau bị skip.
     * Trả về: [defineId(String), defineType(Integer), yearNum(Integer), rankOfYear(Long)]
     */
    @Query(value = """
        SELECT
            agg.define_id                           AS defineId,
            agg.define_type                         AS defineType,
            agg.year_num                            AS yearNum,
            RANK() OVER (
                PARTITION BY agg.define_type, agg.year_num
                ORDER BY agg.total_wins DESC
            )                                       AS rankOfYear
        FROM (
            SELECT
                define_id,
                define_type,
                year_num,
                SUM(result_1st) AS total_wins
            FROM summary_result_year
            GROUP BY define_id, define_type, year_num
        ) agg
        """, nativeQuery = true)
    List<Object[]> calculateRankOfYear();

    /**
     * Tính rank_same_year: xếp hạng của mỗi record (defineId, defineType, yearNum, areaType)
     * dựa trên result_1st, trong phạm vi cùng define_type + year_num + area_type.
     * Dùng RANK() — 2 entity bằng result_1st sẽ có cùng rank.
     * Trả về: [defineId(String), defineType(Integer), yearNum(Integer), areaType(Integer), rankSameYear(Long)]
     */
    @Query(value = """
        SELECT
            define_id                               AS defineId,
            define_type                             AS defineType,
            year_num                                AS yearNum,
            area_type                               AS areaType,
            RANK() OVER (
                PARTITION BY define_type, year_num, area_type
                ORDER BY result_1st DESC
            )                                       AS rankSameYear
        FROM summary_result_year
        """, nativeQuery = true)
    List<Object[]> calculateRankSameYear();

    /**
     * Cập nhật rank_of_year cho tất cả record cùng (defineId, defineType, yearNum).
     * Cần update cả 2 area_type cùng lúc (rank_of_year gộp cả 2 area, nên
     * tất cả record của entity này trong năm đó đều có cùng giá trị rank_of_year).
     */
    @Modifying
    @Query("UPDATE SummaryResultYear s SET s.rankOfYear = :rank " +
           "WHERE s.defineId = :defineId " +
           "AND s.defineType = :defineType " +
           "AND s.yearNum = :yearNum")
    void updateRankOfYear(
            @Param("defineId") String defineId,
            @Param("defineType") Integer defineType,
            @Param("yearNum") Integer yearNum,
            @Param("rank") Integer rank);

    /**
     * Cập nhật rank_same_year cho đúng 1 record theo unique key đầy đủ.
     */
    @Modifying
    @Query("UPDATE SummaryResultYear s SET s.rankSameYear = :rank " +
           "WHERE s.defineId = :defineId " +
           "AND s.defineType = :defineType " +
           "AND s.yearNum = :yearNum " +
           "AND s.areaType = :areaType")
    void updateRankSameYear(
            @Param("defineId") String defineId,
            @Param("defineType") Integer defineType,
            @Param("yearNum") Integer yearNum,
            @Param("areaType") Integer areaType,
            @Param("rank") Integer rank);
}
