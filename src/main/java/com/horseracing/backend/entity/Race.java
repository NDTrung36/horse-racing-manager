package com.horseracing.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "race")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Race {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "address")
    private String address;

    @Column(name = "count_number")
    private Integer countNumber;

    @Column(name = "count_day")
    private Integer countDay;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "direction")
    private String direction;

    @Column(name = "level")
    private String level;

    @Column(name = "name")
    private String name;

    @Column(name = "race_id", length = 50)
    private String raceId;

    @Column(name = "race_length")
    private Integer raceLength;

    @Column(name = "r_number")
    private String rNumber;

    @Column(name = "race_type", length = 10)
    private String raceType;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "prize_money", length = 50)
    private String prizeMoney;

    @Column(name = "track_direction", length = 10)
    private String trackDirection;

    @Column(name = "number_horses")
    private Integer numberHorses;

    @Column(name = "area_type")
    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.TINYINT)
    //@JdbcTypeCode(SqlTypes.TINYINT) để tương thích 100% với kiểu dữ liệu tinyint trong DB
    private Integer areaType;

    @Column(name = "level_id")
    private Integer levelId;
}
