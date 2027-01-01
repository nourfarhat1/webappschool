package com.workshop.rewardservice.client;

import com.workshop.rewardservice.client.fallback.TipClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "TIP", fallback = TipClientFallback.class)
public interface TipClient {

    @GetMapping("/api/tips/hello")
    String hello();
}
