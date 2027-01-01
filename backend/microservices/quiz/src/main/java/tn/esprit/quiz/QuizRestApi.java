package tn.esprit.quiz;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.quiz.service.QuizEventProducer;

@RestController
@RequestMapping("/api/quizzes")
public class QuizRestApi {

    private final QuizEventProducer eventProducer;

    public QuizRestApi(QuizEventProducer eventProducer) {
        this.eventProducer = eventProducer;
    }

    @GetMapping("/hello")
    public String sayHello() {
        return "Hello from Eco-Quiz";
    }

    @PostMapping("/publish")
    public String publishQuiz(@RequestParam(name = "message", defaultValue = "Quiz completed with score 90%") String message) {
        eventProducer.publishQuizCompleted(message);
        return "Quiz event published: " + message;
    }
}
