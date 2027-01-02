package tn.esprit.tip.service;

import org.springframework.amqp.AmqpException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.tip.Tip;
import tn.esprit.tip.TipRepository;
import tn.esprit.tip.TipRequest;

import java.util.List;

@Service
public class TipService {

    private final TipRepository repository;
    private final TipEventProducer eventProducer;

    public TipService(TipRepository repository, TipEventProducer eventProducer) {
        this.repository = repository;
        this.eventProducer = eventProducer;
    }

    public List<Tip> getAll() {
        return repository.findAll();
    }

    public Tip getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tip not found: " + id));
    }

    public Tip create(TipRequest request) {
        Tip tip = repository.save(apply(new Tip(), request));
        try {
            eventProducer.publishTipCreated("New tip " + tip.getId() + ": " + tip.getTitle());
        } catch (AmqpException e) {
            // The tip is already saved, so a RabbitMQ outage must not fail the request
            System.out.println("[TIP] Could not send event: " + e.getMessage());
        }
        return tip;
    }

    public Tip update(Long id, TipRequest request) {
        return repository.save(apply(getById(id), request));
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }

    private Tip apply(Tip tip, TipRequest request) {
        tip.setTitle(request.title());
        tip.setContent(request.content());
        tip.setCategory(request.category());
        return tip;
    }
}
