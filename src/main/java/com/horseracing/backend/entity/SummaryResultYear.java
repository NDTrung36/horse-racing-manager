// com/horseracing/backend/entity/SummaryResultYear.java
package com.horseracing.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Thống kê kết quả đua theo năm của 1 thực thể (ngựa/jockey/trainer/owner),
 * chia theo khu vực (trung ương / địa phương).
 * Unique index: (define_id, define_type, year_num, area_type)
 */
@Entity
@Table(name = "summary_result_year", uniqueConstraints = @UniqueConstraint(name = "UNIQUE_id_type_year_area", columnNames = {
        "define_id", "define_type", "year_num", "area_type" }))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SummaryResultYear {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "year_num", nullable = false)
    private Integer yearNum;

    @Column(name = "define_id", nullable = false, length = 50)
    private String defineId;

    /**
     * Loại thực thể: 1=horse, 2=jockey, 3=trainer, 4=owner.
     * Dùng Integer thay vì enum để khớp với DB (int) và dễ query GROUP BY.
     */
    @Column(name = "define_type", nullable = false)
    private Integer defineType;

    /**
     * Khu vực: 0=trung ương, 1=địa phương — khớp với race.area_type.
     * tinyint(4) trong DB → cần @JdbcTypeCode(TINYINT) như Race và RaceDetail.
     */
    @Column(name = "area_type", nullable = false)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.TINYINT)
    private Integer areaType;

    @Column(name = "result_1st", nullable = false)
    private Integer result1st;

    @Column(name = "result_2nd", nullable = false)
    private Integer result2nd;

    @Column(name = "result_3rd", nullable = false)
    private Integer result3rd;

    @Column(name = "result_other", nullable = false)
    private Integer resultOther;

    @Column(name = "total_time_race", nullable = false)
    private Integer totalTimeRace;

    /** Xếp hạng trong năm — null ở lần đầu, tính sau */
    @Column(name = "rank_of_year")
    private Integer rankOfYear;

    /** Xếp hạng trong cùng năm với các thực thể cùng loại — null ở lần đầu */
    @Column(name = "rank_same_year")
    private Integer rankSameYear;

    /** Số lần thắng giải đặc biệt — null ở lần đầu, tính sau */
    @Column(name = "graded_wins")
    private Integer gradedWins;

    /** Thống kê giải đặc biệt — null ở lần đầu, tính sau */
    @Column(name = "graded_stats")
    private Integer gradedStats;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;
}
