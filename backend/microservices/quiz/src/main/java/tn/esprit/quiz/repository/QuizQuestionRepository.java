package tn.esprit.quiz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.quiz.entities.QuizQuestion;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {
}
