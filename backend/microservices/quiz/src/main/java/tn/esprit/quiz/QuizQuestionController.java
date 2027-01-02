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
import tn.esprit.quiz.dto.PlayQuestion;
import tn.esprit.quiz.dto.QuestionAnswer;
import tn.esprit.quiz.entities.QuizQuestion;
import tn.esprit.quiz.service.QuizQuestionService;

import java.util.List;

@RestController
@RequestMapping("/api/quizzes/questions")
public class QuizQuestionController {

    private final QuizQuestionService service;

    public QuizQuestionController(QuizQuestionService service) {
        this.service = service;
    }

    @GetMapping
    public List<QuizQuestion> getAll() {
        return service.getAll();
    }


    @GetMapping("/play")
    public List<PlayQuestion> play(@RequestParam(name = "topic", required = false) String topic,
                                   @RequestParam(name = "count", defaultValue = "5") int count) {
        return service.newGame(topic, count);
    }

    @GetMapping("/{id}")
    public QuizQuestion getById(@PathVariable("id") Long id) {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuizQuestion create(@RequestBody QuizQuestion question) {
        return service.create(question);
    }

    @PostMapping("/{id}/answer")
    public AnswerResult answer(@PathVariable("id") Long id, @RequestBody QuestionAnswer answer) {
        return service.checkAnswer(id, answer.optionId());
    }

    @PutMapping("/{id}")
    public QuizQuestion update(@PathVariable("id") Long id, @RequestBody QuizQuestion question) {
        return service.update(id, question);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) {
        service.delete(id);
    }
}
