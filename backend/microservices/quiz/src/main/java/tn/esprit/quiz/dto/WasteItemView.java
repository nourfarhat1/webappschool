package tn.esprit.quiz.dto;

// An item without its correct bin, so the game does not reveal the answer
public record WasteItemView(Long id, String name) {
}
