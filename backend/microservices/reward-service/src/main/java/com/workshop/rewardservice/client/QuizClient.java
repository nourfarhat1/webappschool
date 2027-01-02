package com.workshop.rewardservice.client;

import com.workshop.rewardservice.client.fallback.QuizClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "QUIZ", fallback = QuizClientFallback.class)
public interface QuizClient {

    @GetMapping("/api/quizzes/hello")
    String sayHello();
}
