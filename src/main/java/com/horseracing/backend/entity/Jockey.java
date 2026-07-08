package com.horseracing.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "jockey")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Jockey {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "birth_place")
    private String birthPlace;

    @Column(name = "birthday")
    private LocalDate birthday;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "debut_year")
    private Integer debutYear;

    @Column(name = "distance")
    private String distance;

    @Column(name = "height")
    private Integer height;

    @Column(name = "jockey_id", length = 50)
    private String jockeyId;

    @Column(name = "name")
    private String name;

    @Column(name = "weight")
    private Integer weight;
}
