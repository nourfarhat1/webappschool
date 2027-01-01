package com.workshop.rewardservice.service;

import com.workshop.rewardservice.entities.BadgeLevel;
import com.workshop.rewardservice.entities.ClassReward;

import java.util.List;

public interface ClassRewardService {

    ClassReward create(ClassReward reward);

    List<ClassReward> getAll();

    ClassReward getById(Long id);

    ClassReward update(Long id, ClassReward reward);

    void delete(Long id);

    List<ClassReward> getByBadge(BadgeLevel badge);

    List<ClassReward> getByGovernorate(String governorate);
}
