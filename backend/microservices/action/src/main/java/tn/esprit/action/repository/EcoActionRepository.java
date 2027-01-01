package tn.esprit.action.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.action.entities.ActionCategory;
import tn.esprit.action.entities.EcoAction;

import java.util.List;

public interface EcoActionRepository extends JpaRepository<EcoAction, Long> {

    List<EcoAction> findByClassroomId(Long classroomId);

    List<EcoAction> findByCategory(ActionCategory category);
}