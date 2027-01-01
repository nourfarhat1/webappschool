package com.workshop.rewardservice.controller;

import com.workshop.rewardservice.client.ActionClient;
import com.workshop.rewardservice.client.AiPredictorRabbitClient;
import com.workshop.rewardservice.client.QuizClient;
import com.workshop.rewardservice.client.SchoolClient;
import com.workshop.rewardservice.client.TipClient;
import com.workshop.rewardservice.dto.PredictionRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class RewardController {

    private final SchoolClient schoolClient;
    private final ActionClient actionClient;
    private final QuizClient quizClient;
    private final TipClient tipClient;
    private final AiPredictorRabbitClient aiPredictorRabbitClient;

    public RewardController(SchoolClient schoolClient,
                            ActionClient actionClient,
                            QuizClient quizClient,
                            TipClient tipClient,
                            AiPredictorRabbitClient aiPredictorRabbitClient) {
        this.schoolClient = schoolClient;
        this.actionClient = actionClient;
        this.quizClient = quizClient;
        this.tipClient = tipClient;
        this.aiPredictorRabbitClient = aiPredictorRabbitClient;
    }

    @GetMapping("/reward")
    public String getRewardGreeting() {
        return "ٱلسَّلَامُ عَلَيْكُمْ";
    }

    @GetMapping("/rewards/test/school")
    public String testSchool() {
        return schoolClient.hello();
    }

    @GetMapping("/rewards/test/action")
    public String testAction() {
        return actionClient.hello();
    }

    @GetMapping("/rewards/test/quiz")
    public String testQuiz() {
        return quizClient.sayHello();
    }

    @GetMapping("/rewards/test/tip")
    public String testTip() {
        return tipClient.hello();
    }

    @GetMapping("/rewards/test/clients")
    public Map<String, String> testAllFeignClients() {
        Map<String, String> results = new LinkedHashMap<>();
        results.put("school", schoolClient.hello());
        results.put("action", actionClient.hello());
        results.put("quiz", quizClient.sayHello());
        results.put("tip", tipClient.hello());
        return results;
    }

    @PostMapping("/rewards/ai/predict")
    public ResponseEntity<?> predictViaRabbitMq(@RequestBody PredictionRequest request) {
        try {
            return aiPredictorRabbitClient.predict(request)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
                            .body("Timed out waiting for ai-predictor RabbitMQ reply (10s). Make sure ai-predictor is running."));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body("RabbitMQ AI call failed: " + e.getMessage());
        }
    }
}
