package com.horseracing.backend.entity;

import com.horseracing.backend.entity.converter.HorseSexConverter;
import com.horseracing.backend.entity.enums.HorseSex;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "race_detail")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RaceDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "area_type")
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.TINYINT)
    private Integer areaType;

    @Column(name = "race_id", length = 50)
    private String raceId;

    @Column(name = "table_race_id")
    private Long tableRaceId;

    @Column(name = "result_number")
    private Integer resultNumber;

    @Column(name = "waku")
    private Integer waku;

    @Column(name = "horse_number")
    private Integer horseNumber;

    @Column(name = "horse_id", length = 50)
    private String horseId;

    @Column(name = "horse_sex")
    @Convert(converter = HorseSexConverter.class)
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.TINYINT)
    private HorseSex horseSex;


    @Column(name = "weight")
    private Float weight;

    @Column(name = "jockey_id", length = 50)
    private String jockeyId;

    @Column(name = "result_time")
    private Float resultTime;

    @Column(name = "result_diff_time")
    private String resultDiffTime;

    @Column(name = "horse_popularity")
    private Integer horsePopularity;

    @Column(name = "win_rate")
    private Float winRate;

    @Column(name = "back_3f")
    private Float back3f;

    @Column(name = "corner")
    private Integer corner;

    @Column(name = "corner_info")
    private String cornerInfo;

    @Column(name = "trainer_id", length = 50)
    private String trainerId;

    @Column(name = "horse_weight")
    private Integer horseWeight;

    @Column(name = "horse_weight_change")
    private Integer horseWeightChange;

    @Column(name = "prize_money", length = 20)
    private String prizeMoney;

    @Column(name = "passing_order")
    private Integer passingOrder;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
