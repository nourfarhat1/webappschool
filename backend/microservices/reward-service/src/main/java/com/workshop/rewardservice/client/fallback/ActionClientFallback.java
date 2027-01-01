package com.workshop.rewardservice.client.fallback;

import com.workshop.rewardservice.client.ActionClient;
import org.springframework.stereotype.Component;

@Component
public class ActionClientFallback implements ActionClient {

    @Override
    public String hello() {
        return "Fallback: ACTION service is currently unavailable.";
    }
}
