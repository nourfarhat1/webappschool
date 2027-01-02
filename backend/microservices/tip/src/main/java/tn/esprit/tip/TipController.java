package tn.esprit.tip;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.tip.service.TipEventProducer;
import tn.esprit.tip.service.TipService;

import java.util.List;

@RestController
@RequestMapping("/api/tips")
public class TipController {

    private final TipEventProducer eventProducer;

    private final TipService service;

    @Value("${tip.welcome-message:Hello World from Tip Microservice!}")
    private String welcomeMessage;

    public TipController(TipEventProducer eventProducer, TipService service) {
        this.eventProducer = eventProducer;
        this.service = service;
    }

    @GetMapping
    public List<Tip> getAll() {
        return service.getAll();
    }

    @GetMapping("/{id}")
    public Tip getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Tip create(@Valid @RequestBody TipRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public Tip update(@PathVariable Long id, @Valid @RequestBody TipRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/hello")
    public String hello() {
        return welcomeMessage;
    }

    @PostMapping("/publish")
    public String publishTip(@RequestParam(defaultValue = "New eco tip created") String message) {
        eventProducer.publishTipCreated(message);
        return "Tip event published: " + message;
    }
}
