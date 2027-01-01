package com.workshop.rewardservice.client.fallback;

import com.workshop.rewardservice.client.QuizClient;
import org.springframework.stereotype.Component;

@Component
public class QuizClientFallback implements QuizClient {

    @Override
    public String sayHello() {
        return "Fallback: QUIZ service is currently unavailable.";
    }
}
