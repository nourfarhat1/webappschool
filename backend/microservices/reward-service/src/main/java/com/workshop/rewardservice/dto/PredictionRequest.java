package com.workshop.rewardservice.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

public record PredictionRequest(
        @JsonProperty("student_count") @JsonAlias("studentCount") int studentCount,
        @JsonProperty("water_actions") @JsonAlias("waterActions") int waterActions,
        @JsonProperty("waste_actions") @JsonAlias("wasteActions") int wasteActions,
        @JsonProperty("energy_actions") @JsonAlias("energyActions") int energyActions,
        @JsonProperty("avg_quiz_score") @JsonAlias("avgQuizScore") double avgQuizScore
) {
}
