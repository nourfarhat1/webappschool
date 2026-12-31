package com.workshop.rewardservice.controller;

import com.workshop.rewardservice.entities.BadgeLevel;
import com.workshop.rewardservice.entities.ClassReward;
import com.workshop.rewardservice.service.ClassRewardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rewards")
@RequiredArgsConstructor
public class ClassRewardController {

    private final ClassRewardService service;

    @PostMapping
    public ResponseEntity<ClassReward> create(@RequestBody ClassReward reward) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(reward));
    }

    @GetMapping
    public List<ClassReward> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ClassReward getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public ClassReward update(
            @PathVariable Long id,
            @RequestBody ClassReward reward) {
        return service.update(id, reward);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/badge/{badge}")
    public List<ClassReward> getByBadge(@PathVariable BadgeLevel badge) {
        return service.getByBadge(badge);
    }

    @GetMapping("/governorate/{governorate}")
    public List<ClassReward> getByGovernorate(
            @PathVariable String governorate) {
        return service.getByGovernorate(governorate);
    }
}
