package com.workshop.rewardservice.controller;

import com.workshop.rewardservice.client.ActionClient;
import com.workshop.rewardservice.client.AiPredictorClient;
import com.workshop.rewardservice.client.AiPredictorRabbitClient;
import com.workshop.rewardservice.client.QuizClient;
import com.workshop.rewardservice.client.SchoolClient;
import com.workshop.rewardservice.client.TipClient;
import com.workshop.rewardservice.dto.PredictionRequest;
import com.workshop.rewardservice.dto.PredictionResponse;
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
    private final AiPredictorClient aiPredictorClient;
    private final AiPredictorRabbitClient aiPredictorRabbitClient;

    public RewardController(SchoolClient schoolClient,
                            ActionClient actionClient,
                            QuizClient quizClient,
                            TipClient tipClient,
                            AiPredictorClient aiPredictorClient,
                            AiPredictorRabbitClient aiPredictorRabbitClient) {
        this.schoolClient = schoolClient;
        this.actionClient = actionClient;
        this.quizClient = quizClient;
        this.tipClient = tipClient;
        this.aiPredictorClient = aiPredictorClient;
        this.aiPredictorRabbitClient = aiPredictorRabbitClient;
    }

    @GetMapping("/rewards/ai")
    public ResponseEntity<String> getAiGreeting() {
        aiPredictorRabbitClient.sendHello("Hello from reward-service");
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Hello message queued");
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
    public ResponseEntity<PredictionResponse> predictViaFeign(@RequestBody PredictionRequest request) {
        return ResponseEntity.ok(aiPredictorClient.predict(request));
    }
}
