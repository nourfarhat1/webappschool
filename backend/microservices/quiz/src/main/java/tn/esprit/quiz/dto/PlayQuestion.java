package tn.esprit.quiz.dto;

import tn.esprit.quiz.entities.QuestionType;

import java.util.List;

// A question as the class sees it while playing
public record PlayQuestion(Long id, String topic, String questionText, QuestionType type, List<PlayOption> options) {
}
