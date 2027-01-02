package tn.esprit.quiz.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.quiz.dto.AnswerResult;
import tn.esprit.quiz.dto.PlayOption;
import tn.esprit.quiz.dto.PlayQuestion;
import tn.esprit.quiz.entities.QuestionType;
import tn.esprit.quiz.entities.QuizOption;
import tn.esprit.quiz.entities.QuizQuestion;
import tn.esprit.quiz.repository.QuizQuestionRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuizQuestionService {

    private final QuizQuestionRepository repository;

    public QuizQuestionService(QuizQuestionRepository repository) {
        this.repository = repository;
    }

    public List<QuizQuestion> getAll() {
        return repository.findAll();
    }

    public QuizQuestion getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found with id: " + id));
    }

    @Transactional
    public QuizQuestion create(QuizQuestion question) {
        validate(question);
        question.setId(null);
        question.getOptions().forEach(option -> option.setId(null));
        return repository.save(question);
    }

    @Transactional
    public QuizQuestion update(Long id, QuizQuestion question) {
        validate(question);
        QuizQuestion existing = getById(id);
        existing.setTopic(question.getTopic());
        existing.setQuestionText(question.getQuestionText());
        existing.setType(question.getType());
        existing.setExplanation(question.getExplanation());

        // Replace the old options with the new ones
        question.getOptions().forEach(option -> option.setId(null));
        existing.getOptions().clear();
        existing.getOptions().addAll(question.getOptions());
        return repository.saveAndFlush(existing);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getById(id));
    }

    // Picks random questions for a game, without showing the correct answers
    @Transactional(readOnly = true)
    public List<PlayQuestion> newGame(String topic, int count) {
        if (count < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "count must be at least 1");
        }
        List<QuizQuestion> questions = new ArrayList<>(repository.findAll());
        if (topic != null && !topic.isBlank()) {
            questions.removeIf(question -> !topic.equalsIgnoreCase(question.getTopic()));
        }
        Collections.shuffle(questions);
        return questions.stream().limit(count).map(this::toPlayQuestion).toList();
    }

    private PlayQuestion toPlayQuestion(QuizQuestion question) {
        List<PlayOption> options = new ArrayList<>();
        question.getOptions().forEach(option -> options.add(new PlayOption(option.getId(), option.getOptionText())));
        // Mix the options, but keep True before False
        if (question.getType() != QuestionType.TRUE_FALSE) {
            Collections.shuffle(options);
        }
        return new PlayQuestion(question.getId(), question.getTopic(), question.getQuestionText(), question.getType(), options);
    }

    // Checks one answer and gives the explanation
    @Transactional(readOnly = true)
    public AnswerResult checkAnswer(Long id, Long optionId) {
        QuizQuestion question = getById(id);
        QuizOption chosen = question.getOptions().stream()
                .filter(option -> option.getId().equals(optionId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "This option does not belong to question " + id));

        String correctAnswer = question.getOptions().stream()
                .filter(option -> Boolean.TRUE.equals(option.getIsCorrect()))
                .map(QuizOption::getOptionText)
                .collect(Collectors.joining(", "));
        return new AnswerResult(Boolean.TRUE.equals(chosen.getIsCorrect()), correctAnswer, question.getExplanation());
    }

    private void validate(QuizQuestion question) {
        if (question.getQuestionText() == null || question.getQuestionText().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "questionText is required");
        }
        List<QuizOption> options = question.getOptions();
        if (options == null || options.size() < 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A question needs at least 2 options");
        }
        long correctCount = options.stream().filter(option -> Boolean.TRUE.equals(option.getIsCorrect())).count();
        if (correctCount == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "At least one option must be correct");
        }
        if (question.getType() == null) {
            question.setType(QuestionType.MULTIPLE_CHOICE);
        }
        if (question.getType() == QuestionType.TRUE_FALSE && (options.size() != 2 || correctCount != 1)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A TRUE_FALSE question needs exactly 2 options and 1 correct answer");
        }
    }
}
