package tn.esprit.tip;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.tip.service.TipEventProducer;

@RestController
@RequestMapping("/api/tips")
public class TipController {

    private final TipEventProducer eventProducer;

    public TipController(TipEventProducer eventProducer) {
        this.eventProducer = eventProducer;
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello World from Tip Microservice!";
    }

    @PostMapping("/publish")
    public String publishTip(@RequestParam(defaultValue = "New eco tip created") String message) {
        eventProducer.publishTipCreated(message);
        return "Tip event published: " + message;
    }
}
