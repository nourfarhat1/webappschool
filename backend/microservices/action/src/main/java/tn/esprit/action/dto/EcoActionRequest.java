package tn.esprit.action.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import tn.esprit.action.entities.ActionCategory;

import java.time.LocalDate;
import java.util.UUID;

public record EcoActionRequest(
        @NotNull Long classroomId,
        @NotNull UUID loggedById,
        @NotNull ActionCategory category,
        @NotBlank String description,
        @NotNull @Positive Integer pointsEarned,
        LocalDate actionDate
) {}