package com.workshop.rewardservice.client.fallback;

import com.workshop.rewardservice.client.SchoolClient;
import org.springframework.stereotype.Component;

@Component
public class SchoolClientFallback implements SchoolClient {

    @Override
    public String hello() {
        return "Fallback: SCHOOL service is currently unavailable.";
    }
}
