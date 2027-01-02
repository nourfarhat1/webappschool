package com.workshop.rewardservice.client.fallback;

import com.workshop.rewardservice.client.AiPredictorClient;
import com.workshop.rewardservice.dto.PredictionRequest;
import com.workshop.rewardservice.dto.PredictionResponse;
import org.springframework.stereotype.Component;

@Component
public class AiPredictorClientFallback implements AiPredictorClient {

    @Override
    public PredictionResponse predict(PredictionRequest request) {
        return new PredictionResponse("UNAVAILABLE", 0, 0, "Fallback: AI-PREDICTOR service is currently unavailable.");
    }
}
