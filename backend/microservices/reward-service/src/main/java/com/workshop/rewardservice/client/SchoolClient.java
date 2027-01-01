package com.workshop.rewardservice.client;

import com.workshop.rewardservice.client.fallback.SchoolClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "SCHOOL", fallback = SchoolClientFallback.class)
public interface SchoolClient {

    @GetMapping("/api/classes/hello")
    String hello();
}
