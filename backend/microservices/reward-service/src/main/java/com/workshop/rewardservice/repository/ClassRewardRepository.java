package com.workshop.rewardservice.repository;

import com.workshop.rewardservice.entities.BadgeLevel;
import com.workshop.rewardservice.entities.ClassReward;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClassRewardRepository extends JpaRepository<ClassReward, Long> {

    List<ClassReward> findByBadge(BadgeLevel badge);

    List<ClassReward> findByGovernorate(String governorate);
}
