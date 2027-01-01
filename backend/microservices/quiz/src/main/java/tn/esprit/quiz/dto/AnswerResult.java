package tn.esprit.quiz.dto;

// What we send back after an answer
public record AnswerResult(boolean correct, String correctAnswer, String explanation) {
}
