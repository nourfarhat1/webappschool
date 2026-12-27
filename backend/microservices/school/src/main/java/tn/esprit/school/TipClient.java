package tn.esprit.school; // adjust if your base package differs

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "TIP", fallback = TipClientFallback.class)
public interface TipClient {
    @GetMapping("/api/tips/hello")
    String getTipHello();
}

@Component
class TipClientFallback implements TipClient {
    @Override
    public String getTipHello() {
        return "Fallback: TIP service is currently unavailable.";
    }
}