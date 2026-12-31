package com.workshop.rewardservice.client;

import com.workshop.rewardservice.client.fallback.ActionClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "ACTION", fallback = ActionClientFallback.class)
public interface ActionClient {

    @GetMapping("/api/actions/hello")
    String hello();
}
