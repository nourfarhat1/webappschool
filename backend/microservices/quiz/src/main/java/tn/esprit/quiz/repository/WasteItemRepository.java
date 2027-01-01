package tn.esprit.quiz.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.quiz.entities.WasteItem;

public interface WasteItemRepository extends JpaRepository<WasteItem, Long> {
}
