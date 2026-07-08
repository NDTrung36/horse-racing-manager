package com.horseracing.backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "horse")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Horse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "birthday")
    private LocalDate birthday;

    @Column(name = "breeder_id", length = 50)
    private String breederId;

    @Column(name = "buy_price")
    private Double buyPrice;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "eng_name")
    private String engName;

    @Column(name = "horse_brother")
    private String horseBrother;

    @Column(name = "horse_father")
    private String horseFather;

    @Column(name = "horse_id", length = 50)
    private String horseId;

    @Column(name = "horse_mother")
    private String horseMother;

    @Column(name = "horse_mother_father")
    private String horseMotherFather;

    @Column(name = "name")
    private String name;

    @Column(name = "origin")
    private String origin;

    @Column(name = "owner_id", length = 50)
    private String ownerId;

    @Column(name = "price_won_center")
    private Double priceWonCenter;

    @Column(name = "price_won_local")
    private Double priceWonLocal;

    @Column(name = "sex")
    private Boolean sex;

    @Column(name = "trainer_id", length = 50)
    private String trainerId;

    @Column(name = "identification", length = 200)
    private String identification;
}
