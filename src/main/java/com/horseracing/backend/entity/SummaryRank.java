// com/horseracing/backend/entity/SummaryRank.java
package com.horseracing.backend.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Tổng hợp số lần thắng và top 3 của toàn bộ thực thể theo loại.
 * Dùng để sort/rank trên UI — không phân năm, không phân khu vực.
 */
@Entity
@Table(name = "summary_rank")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SummaryRank {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Loại thực thể: "horse", "jockey", "trainer", "owner" */
    @Column(name = "type", length = 255)
    private String type;

    /** Tổng số lần về nhất (all-time, all-area) */
    @Column(name = "win_count")
    private Long winCount;

    /** Tổng số lần top 3 (nhất + nhì + ba) */
    @Column(name = "third_count")
    private Long thirdCount;
}
