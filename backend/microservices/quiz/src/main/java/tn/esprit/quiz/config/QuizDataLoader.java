package tn.esprit.quiz.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.esprit.quiz.entities.QuizOption;
import tn.esprit.quiz.entities.QuizQuestion;
import tn.esprit.quiz.repository.QuizQuestionRepository;
import tn.esprit.quiz.service.QuizQuestionService;

import java.util.ArrayList;
import java.util.List;

// Adds sample questions at startup, only when the database is empty
@Component
public class QuizDataLoader implements CommandLineRunner {

    private final QuizQuestionRepository repository;
    private final QuizQuestionService service;

    public QuizDataLoader(QuizQuestionRepository repository, QuizQuestionService service) {
        this.repository = repository;
        this.service = service;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) {
            return;
        }

        // The first answer is always the correct one
        add("WATER", "Which action saves water while brushing your teeth?",
                "Turning off the tap", "Leaving the tap running", "Opening a second tap");
        add("WATER", "Which watering method usually wastes the least water?",
                "Drip irrigation", "Flooding the field", "Using a hose at midday");
        add("WATER", "What should you do when a school tap is leaking?",
                "Report it so it can be repaired", "Ignore it", "Open it more");

        add("WASTE", "Which of these can go into compost?",
                "Vegetable peelings", "Plastic bottles", "Batteries");
        add("WASTE", "What is the best way to reduce plastic waste at school?",
                "Using a reusable bottle", "Buying a new plastic bottle every day", "Throwing bottles in the yard");
        add("WASTE", "Where should used batteries go?",
                "To a special collection point", "In the compost", "In the sink");

        add("ENERGY", "Which bulb uses the least electricity for the same light?",
                "LED bulb", "Incandescent bulb", "Halogen bulb");
        add("ENERGY", "Which of these is a renewable energy source?",
                "Solar energy", "Oil", "Coal");
        add("ENERGY", "What should the last person leaving the classroom do?",
                "Turn off the lights", "Leave the lights on", "Turn on the projector");

        System.out.println("[QUIZ] Sample questions loaded: " + repository.count());
    }

    private void add(String topic, String questionText, String correctAnswer, String... wrongAnswers) {
        List<QuizOption> options = new ArrayList<>();
        options.add(option(correctAnswer, true));
        for (String wrongAnswer : wrongAnswers) {
            options.add(option(wrongAnswer, false));
        }

        QuizQuestion question = new QuizQuestion();
        question.setTopic(topic);
        question.setQuestionText(questionText);
        question.setOptions(options);
        service.create(question);
    }

    private QuizOption option(String text, boolean correct) {
        QuizOption option = new QuizOption();
        option.setOptionText(text);
        option.setIsCorrect(correct);
        return option;
    }
}
