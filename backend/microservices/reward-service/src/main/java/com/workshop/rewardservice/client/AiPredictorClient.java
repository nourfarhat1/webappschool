package com.workshop.rewardservice.client;

import com.workshop.rewardservice.client.fallback.AiPredictorClientFallback;
import com.workshop.rewardservice.dto.PredictionRequest;
import com.workshop.rewardservice.dto.PredictionResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "AI-PREDICTOR", fallback = AiPredictorClientFallback.class)
public interface AiPredictorClient {

    @PostMapping("/api/ai/predict")
    PredictionResponse predict(@RequestBody PredictionRequest request);
}
