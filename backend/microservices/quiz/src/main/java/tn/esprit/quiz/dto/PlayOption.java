package tn.esprit.quiz.dto;

// An option without isCorrect, so the game does not reveal the answer
public record PlayOption(Long id, String optionText) {
}
