package com.workshop.rewardservice.service;

import com.workshop.rewardservice.entities.BadgeLevel;
import com.workshop.rewardservice.entities.ClassReward;
import com.workshop.rewardservice.repository.ClassRewardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ClassRewardServiceImpl implements ClassRewardService {

    private final ClassRewardRepository repository;

    @Override
    public ClassReward create(ClassReward reward) {
        reward.setId(null);
        reward.setCreatedAt(LocalDateTime.now());
        return repository.save(reward);
    }

    @Override
    public List<ClassReward> getAll() {
        return repository.findAll();
    }

    @Override
    public ClassReward getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reward not found with id: " + id));
    }

    @Override
    @Transactional
    public ClassReward update(Long id, ClassReward reward) {
        ClassReward existing = getById(id);

        existing.setRewardName(reward.getRewardName());
        existing.setDescription(reward.getDescription());
        existing.setPoints(reward.getPoints());
        existing.setBadge(reward.getBadge());
        existing.setGovernorate(reward.getGovernorate());
        existing.setActive(reward.isActive());

        return repository.save(existing);
    }

    @Override
    public void delete(Long id) {
        ClassReward existing = getById(id);
        repository.delete(existing);
    }

    @Override
    public List<ClassReward> getByBadge(BadgeLevel badge) {
        return repository.findByBadge(badge);
    }

    @Override
    public List<ClassReward> getByGovernorate(String governorate) {
        return repository.findByGovernorate(governorate);
    }
}
