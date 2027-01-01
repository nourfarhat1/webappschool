package tn.esprit.action;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/actions")
public class ActionController {

    private final ActionEventPublisher publisher;

    public ActionController(ActionEventPublisher publisher) {
        this.publisher = publisher;
    }

    @GetMapping("/hello")
    public String hello() {
        return "Hello World from Action Microservice!";
    }

    @PostMapping("/publish")
    public String publish(@RequestParam(defaultValue = "WATER action logged") String message) {
        publisher.publishActionCreated(message);
        return "Event published: " + message;
    }
}