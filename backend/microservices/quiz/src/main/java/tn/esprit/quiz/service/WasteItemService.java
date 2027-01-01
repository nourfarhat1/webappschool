package tn.esprit.quiz.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.quiz.dto.AnswerResult;
import tn.esprit.quiz.dto.WasteItemView;
import tn.esprit.quiz.entities.WasteBin;
import tn.esprit.quiz.entities.WasteItem;
import tn.esprit.quiz.repository.WasteItemRepository;

import java.util.Collections;
import java.util.List;

@Service
public class WasteItemService {

    private final WasteItemRepository repository;

    public WasteItemService(WasteItemRepository repository) {
        this.repository = repository;
    }

    public List<WasteItem> getAll() {
        return repository.findAll();
    }

    public WasteItem create(WasteItem item) {
        validate(item);
        item.setId(null);
        return repository.save(item);
    }

    public WasteItem update(Long id, WasteItem item) {
        validate(item);
        WasteItem existing = getById(id);
        existing.setName(item.getName());
        existing.setCorrectBin(item.getCorrectBin());
        existing.setExplanation(item.getExplanation());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }

    // Picks random items for a game, without showing the correct bin
    public List<WasteItemView> newGame(int count) {
        if (count < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "count must be at least 1");
        }
        List<WasteItem> items = repository.findAll();
        Collections.shuffle(items);
        return items.stream()
                .limit(count)
                .map(item -> new WasteItemView(item.getId(), item.getName()))
                .toList();
    }

    public AnswerResult checkAnswer(Long id, WasteBin bin) {
        if (bin == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "bin is required");
        }
        WasteItem item = getById(id);
        return new AnswerResult(item.getCorrectBin() == bin, item.getCorrectBin().name(), item.getExplanation());
    }

    private WasteItem getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Waste item not found with id: " + id));
    }

    private void validate(WasteItem item) {
        if (item.getName() == null || item.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name is required");
        }
        if (item.getCorrectBin() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "correctBin is required");
        }
    }
}
