package com.workshop.rewardservice.client.fallback;

import com.workshop.rewardservice.client.TipClient;
import org.springframework.stereotype.Component;

@Component
public class TipClientFallback implements TipClient {

    @Override
    public String hello() {
        return "Fallback: TIP service is currently unavailable.";
    }
}
