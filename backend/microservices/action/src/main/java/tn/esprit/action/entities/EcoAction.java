package tn.esprit.action.entities;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "eco_actions")
public class EcoAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long classroomId;

    private UUID loggedById;

    @Enumerated(EnumType.STRING)
    private ActionCategory category;

    private String description;

    private Integer pointsEarned;

    private LocalDate actionDate;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getClassroomId() { return classroomId; }
    public void setClassroomId(Long classroomId) { this.classroomId = classroomId; }

    public UUID getLoggedById() { return loggedById; }
    public void setLoggedById(UUID loggedById) { this.loggedById = loggedById; }

    public ActionCategory getCategory() { return category; }
    public void setCategory(ActionCategory category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getPointsEarned() { return pointsEarned; }
    public void setPointsEarned(Integer pointsEarned) { this.pointsEarned = pointsEarned; }

    public LocalDate getActionDate() { return actionDate; }
    public void setActionDate(LocalDate actionDate) { this.actionDate = actionDate; }
}