package tn.esprit.action.dto;

import tn.esprit.action.entities.ActionCategory;

import java.time.LocalDate;
import java.util.UUID;

public record EcoActionResponse(
        Long id,
        Long classroomId,
        UUID loggedById,
        ActionCategory category,
        String description,
        Integer pointsEarned,
        LocalDate actionDate
) {}