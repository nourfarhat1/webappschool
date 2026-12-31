package com.workshop.rewardservice.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "class_rewards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClassReward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String rewardName;

    private String description;

    private Integer points;

    @Enumerated(EnumType.STRING)
    private BadgeLevel badge;

    private String governorate;

    private LocalDateTime createdAt;

    private boolean active;
}
