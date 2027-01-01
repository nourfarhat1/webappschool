package tn.esprit.quiz;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.quiz.dto.AnswerResult;
import tn.esprit.quiz.dto.WasteAnswer;
import tn.esprit.quiz.dto.WasteItemView;
import tn.esprit.quiz.entities.WasteItem;
import tn.esprit.quiz.service.WasteItemService;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes/waste-items")
public class WasteGameController {

    private final WasteItemService service;

    public WasteGameController(WasteItemService service) {
        this.service = service;
    }

    @GetMapping("/game")
    public List<WasteItemView> newGame(@RequestParam(name = "count", defaultValue = "5") int count) {
        return service.newGame(count);
    }

    @PostMapping("/{id}/answer")
    public AnswerResult answer(@PathVariable("id") Long id, @RequestBody WasteAnswer answer) {
        return service.checkAnswer(id, answer.bin());
    }

    @GetMapping
    public List<WasteItem> getAll() {
        return service.getAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WasteItem create(@RequestBody WasteItem item) {
        return service.create(item);
    }

    @PutMapping("/{id}")
    public WasteItem update(@PathVariable("id") Long id, @RequestBody WasteItem item) {
        return service.update(id, item);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        service.delete(id);
    }
}
