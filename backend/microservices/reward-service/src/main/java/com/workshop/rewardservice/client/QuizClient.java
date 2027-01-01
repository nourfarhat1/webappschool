package com.workshop.rewardservice.client;

import com.workshop.rewardservice.client.fallback.QuizClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "quiz", url = "${quiz.service.url:http://localhost:8095}", fallback = QuizClientFallback.class)
public interface QuizClient {

    @GetMapping("/quiz/hello")
    String sayHello();
}
