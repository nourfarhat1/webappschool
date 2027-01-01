package com.workshop.rewardservice.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

public record PredictionResponse(
        @JsonProperty("predicted_badge") @JsonAlias("predictedBadge") String predictedBadge,
        @JsonProperty("estimated_water_saved_liters") @JsonAlias("estimatedWaterSavedLiters") double estimatedWaterSavedLiters,
        @JsonProperty("estimated_waste_recycled_kg") @JsonAlias("estimatedWasteRecycledKg") double estimatedWasteRecycledKg,
        @JsonProperty("recommendation") String recommendation
) {
}
